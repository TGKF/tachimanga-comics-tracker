package eu.kanade.tachiyomi.source.model;
public class Page {
    private final int index;
    private final String url,image;
    public Page(int i,String u,String s,android.net.Uri uri){index=i;url=u;image=s;}
    public int getIndex(){return index;}
    public String getImageUrl(){return image;}
    public String getUrl(){return url;}
}
