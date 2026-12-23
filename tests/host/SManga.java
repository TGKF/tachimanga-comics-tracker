package eu.kanade.tachiyomi.source.model;
public interface SManga {
    Companion Companion = new Companion();
    class Companion { public SManga create(){ return new Model(); } }
    String getUrl(); void setUrl(String value);
    String getTitle(); void setTitle(String value);
    String getThumbnail_url(); void setThumbnail_url(String value);
    String getDescription(); void setDescription(String value);
    String getAuthor(); void setAuthor(String value);
    String getArtist(); void setArtist(String value);
    boolean getInitialized(); void setInitialized(boolean value);
    class Model implements SManga {
        private String Url;
        private String Title;
        private String Thumbnail_url;
        private String Description;
        private String Author;
        private String Artist;
        private boolean Initialized;
        public String getUrl(){ return Url; }
        public void setUrl(String value){ Url=value; }
        public String getTitle(){ return Title; }
        public void setTitle(String value){ Title=value; }
        public String getThumbnail_url(){ return Thumbnail_url; }
        public void setThumbnail_url(String value){ Thumbnail_url=value; }
        public String getDescription(){ return Description; }
        public void setDescription(String value){ Description=value; }
        public String getAuthor(){ return Author; }
        public void setAuthor(String value){ Author=value; }
        public String getArtist(){ return Artist; }
        public void setArtist(String value){ Artist=value; }
        public boolean getInitialized(){ return Initialized; }
        public void setInitialized(boolean value){ Initialized=value; }
    }
}
