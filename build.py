"""Build offline if the checked dependencies are already in ../.work."""
import argparse, hashlib, json, os, re, secrets, shutil, subprocess, tempfile, zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parent
CACHE = ROOT.parent / ".work"
OUT = ROOT / "livraison"
JDK = CACHE / "jdk17.0.21_1/bin"
TOOLS = CACHE / "android-14"
ANDROID = CACHE / "android-34/android.jar"
DEPS = json.loads((ROOT / "dependencies.json").read_text())
APK = OUT / "ComicsTracker-fr-1.6.1.apk"
JAR = APK.with_suffix(".jar")

def run(*cmd, **kwargs):
    return subprocess.run([str(x) for x in cmd], check=True, **kwargs)

def sha(file):
    with open(file, "rb") as f:
        return hashlib.file_digest(f, "sha256").hexdigest()

def ensure(deps):
    for name, (url, digest) in deps.items():
        dest = CACHE / name
        if not dest.exists():
            run("curl.exe", "-fLsS", "--retry", "2", url, "-o", dest)
        if sha(dest) != digest:
            raise ValueError(f"SHA-256 incorrect pour {dest}")

def prepare():
    CACHE.mkdir(exist_ok=True)
    OUT.mkdir(exist_ok=True)
    ensure(DEPS)
    for archive, target in [("jdk.zip",JDK/"java.exe"),("tools.zip",TOOLS/"aapt.exe"),("platform.zip",ANDROID)]:
        if not target.exists():
            run("tar.exe","-xf",CACHE/archive,"-C",CACHE)
    with zipfile.ZipFile(CACHE/"tachi160.aar") as aar:
        aar.extract("classes.jar",CACHE)
    return [CACHE / x for x in DEPS if x.endswith(".jar")] + [CACHE/"classes.jar",ANDROID]

def java(name):
    return JDK / (name+".exe")

def compile_java(classes, sources, libs):
    run(java("javac"),"--release","8","-encoding","UTF-8","-classpath",os.pathsep.join(map(str,libs)),
        "-d",classes,*sources)

def sign(src, dest):
    private = ROOT.parent / ".signature-comicstracker"
    private.mkdir(exist_ok=True)
    store, password = private/"extension.p12", private/"pass.txt"
    if not store.exists():
        if password.exists() or dest.exists():
            raise RuntimeError("Clé d’origine absente. Restaurez le dossier privé avant toute mise à jour.")
        password.write_text(secrets.token_urlsafe(36), encoding="ascii")
        run(java("keytool"),"-genkeypair","-alias","ct","-keystore",store,"-storetype","PKCS12",
            "-storepass:file",password,"-keyalg","RSA","-keysize","3072","-validity","10000",
            "-dname","CN=Comics Tracker FR, OU=Extension locale")
    apktool = [java("java"),"-jar",TOOLS/"lib/apksigner.jar"]
    run(*apktool,"sign","--ks",store,"--ks-pass","file:"+str(password),"--v4-signing-enabled","false","--out",dest,src)
    result = run(*apktool,"verify","--verbose","--print-certs",dest,stdout=subprocess.PIPE)
    text = result.stdout.decode("utf8","replace")
    print(text.split("Signer #1 key")[0])
    cert = re.search("certificate SHA-256 digest: ([0-9a-f]{64})",text).group(1)
    (OUT/"certificat.sha256").write_text(cert+"\n")

def build_jar(tmp, classes, resources):
    private = ROOT.parent / ".signature-comicstracker"
    jar = tmp/"unsigned.jar"
    with zipfile.ZipFile(jar,"w",compression=zipfile.ZIP_DEFLATED) as out:
        out.write(ROOT/"AndroidManifest.xml","AndroidManifest.xml")
        for cls in classes.rglob("*.class"):
            out.write(cls,cls.relative_to(classes).as_posix())
        with zipfile.ZipFile(resources) as apk:
            for name in apk.namelist():
                if name.startswith(("res/","assets/")) or name=="resources.arsc":
                    out.writestr(name,apk.read(name))
        with zipfile.ZipFile(CACHE/"minimal-json-0.9.5.jar") as lib:
            for name in lib.namelist():
                if name.endswith(".class"): out.writestr(name,lib.read(name))
    run(java("jarsigner"),"-keystore",private/"extension.p12","-storepass:file",private/"pass.txt",
        "-sigfile","CERT","-signedjar",JAR,jar,"ct",stdout=subprocess.PIPE)
    run(java("jarsigner"),"-verify","-strict","-keystore",private/"extension.p12",
        "-storepass:file",private/"pass.txt",JAR,"ct",stdout=subprocess.PIPE)
    (OUT/"SHA256SUMS.txt").write_text("".join(sha(f)+"  "+f.name+"\n" for f in (APK,JAR)))
    print("JAR signé et vérifié")

def build(tmp, classes, libs):
    unsigned, aligned = tmp/"unsigned.apk",tmp/"aligned.apk"
    run(TOOLS/"aapt.exe","package","-f","-M",ROOT/"AndroidManifest.xml","-S",ROOT/"res",
        "-A",ROOT/"assets","-I",ANDROID,"-F",unsigned)
    args = [java("java"),"-cp",TOOLS/"lib/d8.jar","com.android.tools.r8.D8","--release",
            "--min-api","21","--lib",ANDROID,"--output",tmp]
    for jar in libs:
        if jar!=ANDROID and not jar.name.startswith("minimal-json"):
            args.extend(["--classpath",jar])
    run(*args,*classes.rglob("*.class"),CACHE/"minimal-json-0.9.5.jar")
    with zipfile.ZipFile(unsigned,"a") as apk:
        apk.write(tmp/"classes.dex","classes.dex",compress_type=zipfile.ZIP_DEFLATED)
    run(TOOLS/"zipalign.exe","-f","4",unsigned,aligned)
    sign(aligned,APK)
    build_jar(tmp,classes,unsigned)
    run(TOOLS/"zipalign.exe","-c","4",APK)
    manifest = run(TOOLS/"aapt.exe","dump","xmltree",APK,"AndroidManifest.xml",stdout=subprocess.PIPE).stdout
    for attr in [b"tachiyomi.extension.class",b".ComicsTracker",b"tachiyomix.extensionLib",b"1.6.1"]:
        assert attr in manifest
    dump = run(TOOLS/"dexdump.exe",tmp/"classes.dex",stdout=subprocess.PIPE).stdout
    assert b"Leu/kanade/tachiyomi/extension/fr/comicstracker/ComicsTracker;" in dump
    assert b"Leu/kanade/tachiyomi/source/online/HttpSource;" in dump
    run(os.sys.executable, ROOT/"depot.py")

def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--test",action="store_true")
    parser.add_argument("--live",action="store_true")
    parser.add_argument("--sweep",action="store_true")
    parser.add_argument("--no-apk",action="store_true")
    parser.add_argument("--from-jar",action="store_true")
    parser.add_argument("--modern",action="store_true")
    args = parser.parse_args()
    libs = prepare()
    with tempfile.TemporaryDirectory(dir=CACHE) as d:
        tmp = Path(d)
        classes = tmp/"classes"
        compile_java(classes, (ROOT/"src").glob("*.java"),libs)
        if args.test or args.live or args.sweep:
            mocks = tmp/"host"
            compile_java(mocks,(ROOT/"tests/host").glob("*.java"),libs)
            cp = [mocks,classes]+libs
            compile_java(mocks,[ROOT/"tests/Tests.java"],cp)
            run(java("java"),"-Dfile.encoding=UTF-8","-cp",os.pathsep.join(map(str,cp)),
                "eu.kanade.tachiyomi.extension.fr.comicstracker.Tests")
            if args.from_jar or args.live or args.sweep:
                if args.from_jar:
                    cp = [mocks,JAR]+[lib for lib in libs if not lib.name.startswith("minimal-json")]
                compile_java(mocks,[ROOT/"tests/LiveTests.java"],cp)
                if args.modern:
                    modern = json.loads((ROOT/"tests/modern.json").read_text())
                    ensure(modern)
                    cp = [CACHE/x for x in modern]+[p for p in cp if not p.name.startswith(("jsoup-","kotlin-","okhttp-","okio-"))]
                run(java("java"),"-Dfile.encoding=UTF-8","-cp",os.pathsep.join(map(str,cp)),
                    "validation.LiveTests","sweep" if args.sweep else "live" if args.live else "load")
        if not args.no_apk:
            build(tmp,classes,libs)

if __name__=="__main__":
    main()
