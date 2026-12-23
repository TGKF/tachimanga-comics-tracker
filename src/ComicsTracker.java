package eu.kanade.tachiyomi.extension.fr.comicstracker;

import com.eclipsesource.json.*;
import eu.kanade.tachiyomi.source.online.HttpSource;
import eu.kanade.tachiyomi.source.model.*;
import java.io.IOException;
import java.util.*;
import okhttp3.*;
import static eu.kanade.tachiyomi.extension.fr.comicstracker.Catalog.*;

public final class ComicsTracker extends HttpSource {
    @Override public String getName() { return "Comics Tracker"; }
    @Override public String getLang() { return "fr"; }
    @Override public String getBaseUrl() { return SITE; }
    @Override public boolean getSupportsLatest() { return true; }
    @Override public long getId() { return 7468849851372889790L; }
    @Override protected Headers.Builder headersBuilder() {
        return super.headersBuilder().set("Referer",SITE+"/").set("Accept-Language","fr");
    }

    private Request get(String url) {
        return new Request.Builder().url(url).headers(getHeaders()).build();
    }
    private static String body(Response response) {
        try {
            if (response.code()==401 || response.code()==403) throw error("Accès refusé par le site.");
            if (response.code()==429) throw error("Trop de requêtes. Réessayez plus tard.");
            if (!response.isSuccessful() || response.body()==null) throw error("Réponse HTTP "+response.code()+".");
            return response.body().string();
        } catch (IOException e) {
            throw error("Réponse réseau incomplète.");
        } finally { response.close(); }
    }
    @Override protected Request popularMangaRequest(int page) {
        if (page<1 || page>LETTERS.length+1) throw error("Page du catalogue hors limites.");
        return get(SITE+"/series"+(page==1?"":"/"+LETTERS[page-2]));
    }
    @Override protected MangasPage popularMangaParse(Response r) {
        return listing(props(body(r)),r.request().url().encodedPath());
    }
    @Override protected Request latestUpdatesRequest(int page) { return get(SITE+"/recent"); }
    @Override protected MangasPage latestUpdatesParse(Response r) { return popularMangaParse(r); }

    @Override protected Request searchMangaRequest(int page, String query, FilterList filters) {
        String q = query.replace('#',' ').trim().replaceAll("\\s+"," ");
        if (q.isEmpty()) return popularMangaRequest(page);
        if (q.length()==1) {
            String letter = q.toLowerCase(Locale.ROOT);
            if (letter.matches("[0-9]")) letter = "0-9";
            if (!Arrays.asList(LETTERS).contains(letter)) throw error("Saisissez au moins deux caractères.");
            return get(SITE+"/series/"+letter+"#letter");
        }
        HttpUrl url = HttpUrl.get(SITE+"/api/search").newBuilder().addQueryParameter("q",q)
            .addQueryParameter("scope","all").addQueryParameter("langue","vf")
            .addQueryParameter("page",Integer.toString(page-1)).addQueryParameter("limit","60").build();
        return get(url.toString()).newBuilder().header("Accept","application/json").build();
    }
    @Override protected MangasPage searchMangaParse(Response r) {
        HttpUrl url = r.request().url();
        if (url.encodedPath().equals("/api/search")) return listing(Json.parse(body(r)).asObject(),url.encodedPath());
        MangasPage page = popularMangaParse(r);
        return "letter".equals(url.fragment()) ? new MangasPage(page.getMangas(),false) : page;
    }
    private Request item(String path) {
        if (!path.matches("/(serie|comics)/[A-Za-z0-9_][A-Za-z0-9._-]*(#[A-Za-z0-9_][A-Za-z0-9._-]*)?"))
            throw error("Adresse de fiche invalide.");
        return get(SITE+path);
    }
    @Override public Request mangaDetailsRequest(SManga m) { return item(m.getUrl()); }
    @Override protected Request chapterListRequest(SManga m) { return item(m.getUrl()); }
    @Override protected Request pageListRequest(SChapter c) { return item(c.getUrl()); }
    @Override public String getChapterUrl(SChapter c) { return item(c.getUrl()).url().toString().split("#")[0]; }

    @Override protected SManga mangaDetailsParse(Response r) {
        JsonObject p = props(body(r));
        String score = "";
        if (p.get("edition")!=null) {
            String key = id(str(p.get("edition").asObject(),"id"));
            try {
                Request req = get(SITE+"/api/editions/"+key+"/reviews?langue=vf");
                score = rating(Json.parse(body(getClient().newCall(req).execute())).asObject());
            } catch (IOException | RuntimeException ignored) {
                // Optional public ratings must not prevent opening the book.
            }
        }
        return details(p,score);
    }
    @Override protected List<SChapter> chapterListParse(Response r) { return chapters(props(body(r))); }

    private Reader.Book loadBook(String prefix) {
        Request req = get(Reader.listUrl(prefix)).newBuilder().header("Cache-Control","no-cache").build();
        try {
            Response response = getClient().newCall(req).execute();
            String query = response.header("x-pages-query");
            return new Reader.Book(prefix,body(response),query);
        } catch (IOException ex) {
            throw error("Liste de pages inaccessible. Vérifiez la connexion.");
        }
    }
    @Override protected List<Page> pageListParse(Response r) {
        HttpUrl url = r.request().url();
        JsonObject p = props(body(r));
        if (p.get("edition")==null || !p.get("edition").isObject()) throw error("Édition indisponible.");
        JsonObject e = p.get("edition").asObject();
        if (!readable(e) || !url.encodedPath().equals("/comics/"+id(str(e,"id"))))
            throw error("Lecture en ligne indisponible pour cette édition.");
        return loadBook(str(e,"link")).pages(e,url.fragment(),url.toString());
    }
    @Override protected String imageUrlParse(Response r) {
        r.close();
        throw error("Rechargez le numéro pour obtenir les liens des pages.");
    }

    // The host can keep a page list longer than the CDN query is valid.
    private Reader.Book renewed;
    private static boolean expiring(HttpUrl url) {
        String expires = url.queryParameter("e");
        if (expires==null || !expires.matches("[0-9]{10}")) return false;
        return Long.parseLong(expires) <= System.currentTimeMillis()/1000+60;
    }
    private synchronized String renew(String key, String pageUrl) {
        int hash = pageUrl.lastIndexOf('#');
        okio.ByteString raw = hash<0 ? null : okio.ByteString.decodeBase64(pageUrl.substring(hash+1));
        String prefix = raw==null ? "" : raw.utf8();
        if (!prefix.startsWith("comics/") || !prefix.endsWith("/") || !key.startsWith(prefix) ||
                prefix.equals("comics/")) throw error("Rechargez le numéro pour actualiser les pages.");
        if (renewed==null || !prefix.equals(renewed.prefix) || expiring(HttpUrl.get(renewed.image(key))))
            renewed = loadBook(prefix);
        if (!renewed.keys.contains(key)) throw error("Page modifiée. Rechargez le numéro.");
        return renewed.image(key);
    }
    @Override protected Request imageRequest(Page page) {
        HttpUrl url = HttpUrl.get(page.getImageUrl());
        StringBuilder key = new StringBuilder();
        for (String part : url.pathSegments()) {
            if (part.contains("/") || part.contains("\\") || part.isEmpty()) throw error("Page invalide.");
            if (key.length()>0) key.append('/');
            key.append(part);
        }
        if (!url.toString().startsWith(CDN+"/comics/")) throw error("Hôte d’image inattendu.");
        return get(expiring(url) ? renew(key.toString(),page.getUrl()) : url.toString());
    }
}
