"""Independent package and repository smoke checks. No external service needed."""
from pathlib import Path
import tempfile, hashlib, sys, json, zipfile, shutil
import xml.etree.ElementTree as ET
sys.path.insert(0,str(Path(__file__).resolve().parents[1]))
import depot

import gzip
def decode(data):
 it=iter(data)
 def num(a):
  if a<128:return a
  return (a&127)+128*num(next(it))
 out={}
 for i in it:
  h=num(i)
  if h%8==0:v=num(next(it))
  elif h%8==2:v=bytes(next(it) for _ in range(num(next(it))))
  else:raise ValueError(h)
  out.setdefault(h>>3,[]).append(v)
 return out

def verify():
    real = depot.OUT
    for line in (real/"SHA256SUMS.txt").read_text().splitlines():
        digest, name = line.split()
        assert hashlib.sha256((real/name).read_bytes()).hexdigest()==digest
    with zipfile.ZipFile(real/("ComicsTracker-fr-"+depot.VERSION+".jar")) as jar:
        assert jar.testzip() is None
        root = ET.fromstring(jar.read("AndroidManifest.xml"))
        ns = "{http://schemas.android.com/apk/res/android}"
        assert root.get(ns+"versionCode")=="106001"
        assert root.get("package")==depot.PKG
        attrs = {m.get(ns+"name"):m.get(ns+"value") for m in root.findall("application/meta-data")}
        cls = attrs["tachiyomi.extension.class"].replace(".","/")+".class"
        assert attrs["tachiyomix.extensionLib"]=="1.6"
        assert jar.read(cls).startswith(bytes.fromhex("cafebabe"))
        assert jar.read("META-INF/CERT.RSA")
        assert "resources.arsc" in jar.namelist()
        assert not any(n.startswith(("okhttp3/","org/jsoup/","eu/kanade/tachiyomi/source/","validation/"))
                       or n.endswith("Tests.class") for n in jar.namelist())
    with zipfile.ZipFile(real/("ComicsTracker-fr-"+depot.VERSION+".apk")) as apk:
        assert apk.testzip() is None and apk.read("classes.dex").startswith(b"dex")
        assert b"L"+cls[:-6].encode()+b";" in apk.read("classes.dex")
    with tempfile.TemporaryDirectory() as tmp:
        depot.OUT=Path(tmp)
        for f in real.iterdir():
            if f.suffix in (".apk",".jar",".sha256",".txt"): shutil.copyfile(f,depot.OUT/f.name)
        base="https://example.invalid/ct"
        depot.generate(base)
        target=depot.OUT/"depot"
        store=decode(gzip.decompress((target/"index.pb").read_bytes()))
        listing=decode(store[101][0])
        ext=decode(listing[1][0])
        resources=decode(ext[3][0])
        source=decode(ext[8][0])
        assert store[3][0].decode()==(real/"certificat.sha256").read_text().strip()
        assert source[1]==[depot.SOURCE] and source[3]==[b"fr"]
        assert ext[5]==[106001] and ext[6]==[depot.VERSION.encode()]
        assert sorted(resources)==[1,2,501]
        for field in (1,2,501):
            url=resources[field][0].decode()
            assert url.startswith(base+"/")
            relative=url[len(base)+1:]
            assert (target/relative).read_bytes()==(real/"depot"/relative).read_bytes()
        assert json.loads((target/"index.min.json").read_text())[0]["sources"][0]["id"]==str(depot.SOURCE)
        if len(sys.argv)>1:
            ref=decode(gzip.decompress(Path(sys.argv[1]).read_bytes()))
            example=next(decode(raw) for raw in decode(ref[101][0])[1] if decode(raw)[1]==[b"AnimeSama"])
            assert set(ext)==set(example)
            assert set(resources)==set(decode(example[3][0]))
            assert set(source)==set(decode(example[8][0]))
            print("Champs comparés avec le dépôt de référence")
    depot.OUT=real
    print("Paquets, empreintes, manifeste, protobuf et chemins vérifiés")

if __name__=="__main__":
    verify()
