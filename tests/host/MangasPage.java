package eu.kanade.tachiyomi.source.model;
import java.util.List;
public class MangasPage {
    private final List<SManga> mangas;
    private final boolean more;
    public MangasPage(List<SManga> list,boolean next){mangas=list;more=next;}
    public List<SManga> getMangas(){return mangas;}
    public boolean getHasNextPage(){return more;}
}
