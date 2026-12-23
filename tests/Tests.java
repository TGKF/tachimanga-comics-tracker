package eu.kanade.tachiyomi.extension.fr.comicstracker;

import com.eclipsesource.json.*;
import eu.kanade.tachiyomi.source.model.*;
import eu.kanade.tachiyomi.source.online.HttpSource;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.util.*;
import okhttp3.*;
import static eu.kanade.tachiyomi.extension.fr.comicstracker.Catalog.*;

public final class Tests {
    static final ComicsTracker source = new ComicsTracker();
    static int checks;
    static void check(boolean ok,String what) {
        if (!ok) throw new AssertionError(what);
        checks++;
    }
    static void rejects(Runnable code,String what) {
        try { code.run(); throw new AssertionError(what); }
        catch(IllegalStateException expected) { checks++; }
    }
    static Response response(Request req,int code,String text) {
        return new Response.Builder().request(req).protocol(Protocol.HTTP_1_1).code(code).message("fixture")
            .body(ResponseBody.create(text,MediaType.get("application/json; charset=utf-8"))).build();
    }
    static void offline() throws Exception {
        check(source.getId()==7468849851372889790L && source.getLang().equals("fr"),"id");
        check(source.popularMangaRequest(28).url().encodedPath().equals("/series/0-9"),"fin");
        rejects(()->source.popularMangaRequest(29),"hors limites");
        Request q=source.searchMangaRequest(2,"Été & # 1",null);
        check(q.url().queryParameter("page").equals("1") && q.url().queryParameter("q").equals("Été & 1"),"encodage");
        check(!source.searchMangaParse(response(q,200,"{\"items\":[],\"has_more\":false}")).getHasNextPage(),"aucun résultat");
        for (int c:new int[]{401,403,429,500}) rejects(()->source.searchMangaParse(response(q,c,"{}")),"HTTP");
        rejects(()->props("<html>challenge</html>"),"page sans données");
        rejects(()->id("../private"),"chemin");
        String prefix="comics/Test été/";
        JsonObject e=Json.object().add("id","test").add("link",prefix).add("french_title","Exemple")
            .add("issue_ids",Json.array("x","y")).add("table_content",Json.array(2,4));
        String list=Json.array(prefix+"0.jpg",prefix+"2.png",prefix+"10.jpg",prefix+"fin.WEBP",prefix+"notes.txt").toString();
        Reader.Book b=new Reader.Book(prefix,list,"p=A%2Fb&e=1000000000&s=foo");
        List<Page> first=b.pages(e,"x","test");
        check(first.size()==2 && first.get(0).getIndex()==0 && first.get(1).getIndex()==1,"bornes");
        check(first.get(0).getImageUrl().contains("Test%20%C3%A9t%C3%A9/2.png?p=A%2Fb"),"URL");
        check(first.get(1).getImageUrl().contains("/10.jpg?"),"ordre original");
        check(b.pages(e,"y","test").size()==1 && b.pages(e,null,"test").size()==4,"dernière page");
        rejects(()->b.pages(e,"z","test"),"numéro disparu");
        rejects(()->new Reader.Book(prefix,"[]",null),"vide");
        rejects(()->new Reader.Book(prefix,"[\"comics/x.jpg\"]",null),"autre album");
        rejects(()->source.imageRequest(new Page(0,"","https://example.org/1.jpg",null)),"hôte externe");
        JsonObject p=Json.object().add("frenchEditions",new JsonArray().add(e).add(e))
            .add("serieIssues",new JsonArray().add(Json.object().add("id","x").add("title","#1"))
            .add(Json.object().add("id","y").add("title","#2")));
        check(chapters(p).size()==2 && chapters(p).get(0).getUrl().equals("/comics/test#y"),"ordre inverse");
        e.set("table_content",Json.array(2,7));
        rejects(()->b.pages(e,"x","test"),"sommaire hors limites");
        e.set("table_content",Json.array(4,4));
        check(!indexed(e) && chapters(p).size()==1 && !chapters(p).get(0).getUrl().contains("#"),"repli album");
        e.set("langue","vo");
        rejects(()->chapters(p),"filtre VF");
        check(rating(Json.object().add("average",8).add("rating_count",2)).contains("4,0/5"),"note");
        OkHttpClient client=HttpSource.client;
        try {
            HttpSource.client=new OkHttpClient.Builder().addInterceptor(chain->{
                Request req=chain.request();
                if (req.url().encodedPath().endsWith("/reviews"))return response(req,503,"");
                check(req.url().toString().equals(Reader.listUrl(prefix)),"rechargement du préfixe");
                return response(req,200,list).newBuilder().header("x-pages-query","s=fresh").build();
            }).build();
            check(source.imageRequest(first.get(0)).url().queryParameter("s").equals("fresh"),"renouvellement");
            String html="<script id='__NEXT_DATA__'>{\"props\":{\"pageProps\":{\"edition\":"+e+"}}}</script>";
            check(source.mangaDetailsParse(response(q,200,html)).getTitle().equals("Exemple"),"note facultative");
        } finally {HttpSource.client=client;}
        System.out.println("Hors ligne : "+checks+" contrôles OK");
    }
    public static void main(String[] args) throws Exception { offline(); }
}
