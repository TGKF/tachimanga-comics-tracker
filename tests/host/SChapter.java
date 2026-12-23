package eu.kanade.tachiyomi.source.model;
public interface SChapter {
    Companion Companion = new Companion();
    class Companion { public SChapter create(){ return new Model(); } }
    String getUrl(); void setUrl(String value);
    String getName(); void setName(String value);
    float getChapter_number(); void setChapter_number(float value);
    class Model implements SChapter {
        private String Url;
        private String Name;
        private float Chapter_number;
        public String getUrl(){ return Url; }
        public void setUrl(String value){ Url=value; }
        public String getName(){ return Name; }
        public void setName(String value){ Name=value; }
        public float getChapter_number(){ return Chapter_number; }
        public void setChapter_number(float value){ Chapter_number=value; }
    }
}
