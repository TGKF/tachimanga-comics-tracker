"""Generate legacy indexes and a gzip NetworkExtensionStore for a known HTTPS base."""
import gzip, json, shutil, sys, re, hashlib
from pathlib import Path
from urllib.parse import urlsplit

ROOT = Path(__file__).resolve().parent
OUT = ROOT/"livraison"
PKG = "eu.kanade.tachiyomi.extension.fr.comicstracker"
NAME = "Comics Tracker"
SITE = "https://comics-tracker.net"
VERSION = "1.6.1"
SOURCE = 7468849851372889790
APK = "tachiyomi-fr.comicstracker-v"+VERSION+".apk"
JAR = APK[:-3]+"jar"
PROJECT = "https://github.com/TGKF/tachimanga-comics-tracker"
PUBLIC_BASE = "https://raw.githubusercontent.com/TGKF/tachimanga-comics-tracker/main/livraison/depot"

def varint(n):
    value = bytearray()
    while n>127:
        value.append(128 | (n & 127))
        n >>= 7
    value.append(n)
    return bytes(value)

def field(number,value):
    if isinstance(value,int):
        return varint(number<<3)+varint(value)
    if isinstance(value,str):
        value=value.encode()
    return varint(number<<3|2)+varint(len(value))+value

def store(base,cert):
    icon = base+"/icon/"+PKG+".png"
    resources = field(1,base+"/apk/"+APK)+field(2,icon)+field(501,base+"/jar/"+JAR)
    source = field(1,SOURCE)+field(2,NAME)+field(3,"fr")+field(4,SITE)
    ext = (field(1,NAME)+field(2,PKG)+field(3,resources)+field(4,"1.6")+field(5,106001)
           +field(6,VERSION)+field(7,2)+field(8,source))
    return (field(1,"Comics Tracker FR")+field(2,"CT")+field(3,cert)+field(4,field(1,PROJECT if base==PUBLIC_BASE else base))
            +field(5,icon)+field(101,field(1,ext)))

def generate(base=""):
    base = base.rstrip("/")
    u = urlsplit(base)
    if base and (u.scheme!="https" or not u.hostname or u.query or u.fragment or u.username or " " in base or base.endswith(".pb")):
        raise ValueError("Indiquez l’URL HTTPS publique du dossier sans index.pb.")
    cert = (OUT/"certificat.sha256").read_text().strip()
    if not re.fullmatch("[a-f0-9]{64}",cert):
        raise ValueError("Certificat non reconnu")
    target = OUT/"depot"
    (target/"apk").mkdir(parents=True,exist_ok=True)
    (target/"icon").mkdir(exist_ok=True)
    (target/"jar").mkdir(exist_ok=True)
    src = OUT/("ComicsTracker-fr-"+VERSION+".apk")
    if hashlib.sha256(src.read_bytes()).hexdigest() != (OUT/"SHA256SUMS.txt").read_text().split()[0]:
        raise ValueError("APK différent de celui livré")
    shutil.copyfile(src,target/"apk"/APK)
    jar = src.with_suffix(".jar")
    if hashlib.sha256(jar.read_bytes()).hexdigest() != (OUT/"SHA256SUMS.txt").read_text().split()[2]:
        raise ValueError("JAR différent de celui livré")
    shutil.copyfile(jar,target/"jar"/JAR)
    shutil.copyfile(ROOT/"res/mipmap-xxxhdpi/ic_launcher.png",target/"icon"/(PKG+".png"))
    legacy = [dict(name="Tachiyomi: "+NAME,pkg=PKG,apk=APK,lang="fr",code=106001,version=VERSION,nsfw=0,
              sources=[dict(name=NAME,lang="fr",id=str(SOURCE),baseUrl=SITE,versionId=1)])]
    (target/"index.min.json").write_text(json.dumps(legacy,separators=(",",":")))
    (target/"index.json").write_text(json.dumps(legacy,indent=2))
    meta = dict(name="Comics Tracker FR",shortName="CT",website=PROJECT if base==PUBLIC_BASE else base or SITE,signingKeyFingerprint=cert)
    (target/"repo.json").write_text(json.dumps(dict(meta=meta),indent=2))
    if base:
        (target/"index.pb").write_bytes(gzip.compress(store(base,cert),mtime=0))
        if base==PUBLIC_BASE:
            shutil.copyfile(target/"index.pb", ROOT/"index.pb")
        shutil.make_archive(str(OUT/"depot-https"),"zip",target)
        print(base+"/index.pb")
    else:
        print("Index JSON prêts. Pour index.pb : python depot.py URL_HTTPS_DU_DOSSIER")

if __name__=="__main__":
    if sys.argv[1:]==["--interactive"]:
        generate(input("URL HTTPS du futur dossier public (sans /index.pb) > ").strip())
    else:
        generate(*sys.argv[1:])
