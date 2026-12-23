package validation;

import com.eclipsesource.json.*;
import eu.kanade.tachiyomi.source.model.*;
import eu.kanade.tachiyomi.source.online.HttpSource;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.util.*;
import okhttp3.*;
import eu.kanade.tachiyomi.extension.fr.comicstracker.ComicsTracker;

public final class LiveTests {
    static final HttpSource source = new ComicsTracker();
    static int checks;
    static void check(boolean ok,String what) {
        if (!ok) throw new AssertionError(what);
        checks++;
    }
    static Response fetch(Request req) throws Exception {
        Response r = source.getClient().newCall(req).execute();
        System.out.println("HTTP "+r.code()+" "+req.url().encodedPath());
        if (!r.isSuccessful()) { r.close(); throw new AssertionError("HTTP "+r.code()); }
        return r;
    }
    static SManga find(MangasPage p,String path) {
        for (SManga m:p.getMangas()) if(m.getUrl().equals(path))return m;
        throw new AssertionError("Résultat absent "+path);
    }
    static void picture(Request req) throws Exception {
        try(Response r=fetch(req)){
            byte[] data = r.body().bytes();
            check(data.length>1000 && r.header("Content-Type","").startsWith("image/"),"type image");
            if (data[0]=='R' && data[1]=='I') {
                check(new String(data,8,4,"ASCII").equals("WEBP"),"WebP");
                System.out.println("WebP "+data.length+" octets");
            } else {
                BufferedImage img=ImageIO.read(new java.io.ByteArrayInputStream(data));
                check(img!=null && img.getWidth()>100 && img.getHeight()>100,"image décodable");
                System.out.println("Image décodée "+img.getWidth()+" x "+img.getHeight());
            }
        }
    }
    static void live() throws Exception {
        int start=checks;
        MangasPage featured=source.popularMangaParse(fetch(source.popularMangaRequest(1)));
        check(!featured.getMangas().isEmpty() && featured.getHasNextPage(),"vitrine");
        MangasPage a=source.popularMangaParse(fetch(source.popularMangaRequest(2)));
        check(a.getMangas().size()>1 && a.getHasNextPage(),"lettre A");
        MangasPage b=source.searchMangaParse(fetch(source.searchMangaRequest(1,"B",null)));
        check(!b.getHasNextPage(),"une lettre");
        find(b,"/serie/bone_1991");
        MangasPage latest=source.latestUpdatesParse(fetch(source.latestUpdatesRequest(1)));
        check(latest.getMangas().size()>0 && !latest.getHasNextPage(),"nouveautés");
        MangasPage results=source.searchMangaParse(fetch(source.searchMangaRequest(1,"bone",null)));
        SManga series=find(results,"/serie/bone_1991"), album=find(results,"/comics/bone_1995_t1");
        System.out.println("Vitrine "+featured.getMangas().size()+", A "+a.getMangas().size()+", B "+b.getMangas().size()+
            ", ajouts "+latest.getMangas().size()+", recherche "+results.getMangas().size());
        for (SManga m:Arrays.asList(series,album)) picture(new Request.Builder().headers(source.getHeaders()).url(m.getThumbnail_url()).build());
        SManga detail=source.mangaDetailsParse(fetch(source.mangaDetailsRequest(series)));
        check(detail.getAuthor().contains("Jeff Smith"),"auteur");
        List<SChapter> chapters=source.chapterListParse(fetch(source.chapterListRequest(series)));
        Collections.reverse(chapters);
        check(chapters.size()>=55 && chapters.get(0).getChapter_number()==1 && chapters.get(1).getChapter_number()==2,"numéros");
        System.out.println(detail.getTitle()+" · "+detail.getAuthor()+" · "+chapters.size()+" numéros");
        SManga edition=source.mangaDetailsParse(fetch(source.mangaDetailsRequest(album)));
        check(edition.getDescription().contains("9782840550631"),"ISBN");
        System.out.println(edition.getDescription().split("•")[0]);
        SChapter whole=source.chapterListParse(fetch(source.chapterListRequest(album))).get(0);
        List<Page> all=source.pageListParse(fetch(source.pageListRequest(whole)));
        List<Page> one=source.pageListParse(fetch(source.pageListRequest(chapters.get(0))));
        List<Page> two=source.pageListParse(fetch(source.pageListRequest(chapters.get(1))));
        check(all.size()>=56 && one.size()==26 && two.size()==24,"nombre pages");
        System.out.println("Album "+all.size()+" · #1 "+one.size()+" · #2 "+two.size());
        for(int i=0;i<50;i++) {
            Page part=i<26?one.get(i):two.get(i-26);
            check(part.getIndex()==(i<26?i:i-26) && HttpUrl.get(part.getImageUrl()).encodedPath().equals(
                HttpUrl.get(all.get(i+6).getImageUrl()).encodedPath()),"continuité");
        }
        for (Page page:Arrays.asList(one.get(0),one.get(25),two.get(0))) picture(source.imageRequest(page));
        MangasPage none=source.searchMangaParse(fetch(source.searchMangaRequest(1,"ct_no_such_title_582615",null)));
        check(none.getMangas().isEmpty(),"recherche vide");
        MangasPage bat=source.searchMangaParse(fetch(source.searchMangaRequest(1,"batman",null)));
        check(bat.getHasNextPage(),"pagination");
        MangasPage bat2=source.searchMangaParse(fetch(source.searchMangaRequest(2,"batman",null)));
        check(!bat2.getMangas().isEmpty() && !bat2.getMangas().get(0).getUrl().equals(bat.getMangas().get(0).getUrl()),"page 2");
        System.out.println("En ligne : "+(checks-start)+" contrôles OK");
    }
    static void sweep() throws Exception {
        int start=checks;
        Set<String> seen = new HashSet<>();
        for(int i=2;i<=28;i++) {
            MangasPage letter=source.popularMangaParse(fetch(source.popularMangaRequest(i)));
            check(letter.getHasNextPage()==(i!=28) && !letter.getMangas().isEmpty(),"pagination du catalogue");
            for(SManga m:letter.getMangas()) {
                source.mangaDetailsRequest(m);
                seen.add(m.getUrl());
            }
            Thread.sleep(400);
        }
        System.out.println("Séries VF distinctes : "+seen.size());
        SManga x=find(source.popularMangaParse(fetch(source.popularMangaRequest(1))),"/serie/uncanny_x-men_1963");
        List<SChapter> chapters=source.chapterListParse(fetch(source.chapterListRequest(x)));
        check(chapters.size()>400,"longue série");
        System.out.println("Uncanny X-Men · "+chapters.size()+" chapitres");
        for(SChapter chapter:chapters) {
            if(chapter.getChapter_number()!=1) continue;
            List<Page> pages=source.pageListParse(fetch(source.pageListRequest(chapter)));
            check(!pages.isEmpty(),"X-Men #1");
            picture(source.imageRequest(pages.get(0)));
            break;
        }
        MangasPage recent=source.latestUpdatesParse(fetch(source.latestUpdatesRequest(1)));
        SManga newest=recent.getMangas().get(0);
        List<SChapter> newestCh=source.chapterListParse(fetch(source.chapterListRequest(newest)));
        List<Page> pages=source.pageListParse(fetch(source.pageListRequest(newestCh.get(0))));
        System.out.println(newest.getTitle()+" · "+pages.size()+" pages");
        picture(source.imageRequest(pages.get(0)));
        System.out.println("Catalogue étendu : "+(checks-start)+" contrôles OK");
    }
    public static void main(String[] args) throws Exception {
        System.out.println("Source chargée depuis "+source.getClass().getProtectionDomain().getCodeSource().getLocation());
        if (args[0].equals("live")) live();
        if (args[0].equals("sweep")) sweep();
    }
}
