package eu.kanade.tachiyomi.source.online;
import okhttp3.*;
import eu.kanade.tachiyomi.source.model.*;
import java.util.List;
// Only a host fixture. Production is compiled against the real TachiyomiX AAR.
public abstract class HttpSource {
    public static OkHttpClient client = new OkHttpClient();
    public OkHttpClient getClient(){return client;}
    protected Headers.Builder headersBuilder(){return new Headers.Builder();}
    public final Headers getHeaders(){return headersBuilder().build();}
    public abstract Request popularMangaRequest(int page);
    public abstract MangasPage popularMangaParse(Response r);
    public abstract Request latestUpdatesRequest(int page);
    public abstract MangasPage latestUpdatesParse(Response r);
    public abstract Request searchMangaRequest(int page, String query, FilterList filters);
    public abstract MangasPage searchMangaParse(Response r);
    public abstract Request mangaDetailsRequest(SManga m);
    public abstract Request chapterListRequest(SManga m);
    public abstract Request pageListRequest(SChapter c);
    public abstract SManga mangaDetailsParse(Response r);
    public abstract List<SChapter> chapterListParse(Response r);
    public abstract List<Page> pageListParse(Response r);
    public abstract String imageUrlParse(Response r);
    public abstract Request imageRequest(Page page);
}
