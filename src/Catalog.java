package eu.kanade.tachiyomi.extension.fr.comicstracker;

import com.eclipsesource.json.*;
import java.util.*;
import java.util.regex.*;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Element;
import eu.kanade.tachiyomi.source.model.*;

final class Catalog {
    static final String SITE = "https://comics-tracker.net";
    static final String CDN = "https://images.comics-tracker.net";
    static final String[] LETTERS = "a b c d e f g h i j k l m n o p q r s t u v w x y z 0-9".split(" ");
    private static final Pattern ISSUE = Pattern.compile("#\\s*(\\d+(?:\\.\\d+)?)\\s*$");

    static JsonObject props(String html) {
        Element el = Jsoup.parse(html).getElementById("__NEXT_DATA__");
        if (el == null) throw error("Page du site absente ou accès limité.");
        try {
            return Json.parse(el.data()).asObject().get("props").asObject().get("pageProps").asObject();
        } catch (RuntimeException e) {
            throw error("Format de fiche non reconnu.");
        }
    }

    static IllegalStateException error(String message) {
        return new IllegalStateException("Comics Tracker — " + message);
    }

    static String str(JsonObject o, String name) {
        JsonValue v = o.get(name);
        return v != null && v.isString() ? v.asString().trim() : "";
    }
    static JsonArray array(JsonObject o, String name) {
        JsonValue v = o.get(name);
        return v != null && v.isArray() ? v.asArray() : new JsonArray();
    }
    static String id(String s) {
        if (!s.matches("[A-Za-z0-9_][A-Za-z0-9._-]*")) throw error("Identifiant invalide.");
        return s;
    }
    static boolean vf(JsonObject e) { return !"vo".equals(str(e,"langue")); }
    static boolean readable(JsonObject e) {
        String link = str(e,"link");
        return vf(e) && link.startsWith("comics/") && link.endsWith("/") && !link.contains("../")
            && !link.contains("\\") && !link.contains("/./") && !link.contains("//");
    }
    private static String seriesTitle(JsonObject s) {
        JsonValue year = s.get("year");
        return str(s,"title") + (year != null && year.isNumber() && year.asInt() > 0 ? " (" + year + ")" : "");
    }
    private static SManga card(String url, String title, String cover) {
        if (title.isEmpty()) throw error("Titre manquant.");
        SManga m = SManga.Companion.create();
        m.setTitle(title);
        m.setUrl(url);
        if (!cover.isEmpty()) m.setThumbnail_url(SITE + "/api/image-proxy/" + cover + "?w=400");
        return m;
    }
    static SManga album(JsonObject e) {
        String key = id(str(e,"id"));
        return card("/comics/" + key, str(e,"french_title"), "french-editions/" + key);
    }
    static MangasPage listing(JsonObject root, String path) {
        Map<String,SManga> cards = new LinkedHashMap<>();
        boolean search = path.equals("/api/search");
        boolean recent = path.equals("/recent");
        String key = path.equals("/series") ? "vitrine" : "series";
        if (!recent && (!search || root.getInt("page",0)==0)) {
            for (JsonValue v : array(root,key)) {
                JsonObject s = v.asObject();
                if (s.getInt("albums_vf",1) < 1) continue;
                String first = str(s,"first_issue_id");
                SManga m = card("/serie/" + id(str(s,"id")), seriesTitle(s),
                        first.isEmpty() ? "" : "issues/" + id(first));
                cards.put(m.getUrl(),m);
            }
        }
        if (recent || search) {
            String field = recent ? "editions" : "items";
            if (root.get(field)==null) throw error("Réponse du catalogue invalide.");
            for (JsonValue v : array(root,field)) {
                JsonObject e = v.asObject();
                if (!vf(e) || str(e,"french_title").isEmpty() ||
                        (search && !"french_edition".equals(str(e,"type")))) continue;
                SManga m = album(e);
                cards.put(m.getUrl(),m);
            }
        } else if (root.get(key)==null) throw error("Catalogue indisponible.");
        boolean more = search ? root.getBoolean("has_more",false) :
                !recent && !path.equals("/series/0-9");
        return new MangasPage(new ArrayList<>(cards.values()),more);
    }

    private static List<JsonObject> editions(JsonObject p) {
        List<JsonObject> list = new ArrayList<>();
        for (JsonValue e : array(p,"frenchEditions")) if (readable(e.asObject())) list.add(e.asObject());
        return list;
    }
    private static void credits(SManga m, JsonArray issues, String field) {
        Set<String> names = new LinkedHashSet<>();
        for (JsonValue issue : issues) {
            for (JsonValue person : array(issue.asObject(),field)) {
                if (!person.isString()) continue;
                StringBuilder name = new StringBuilder();
                for (String part : person.asString().split("_")) {
                    if (part.isEmpty()) continue;
                    if (name.length()>0) name.append(' ');
                    name.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
                }
                if (name.length()>0) names.add(name.toString());
                if (names.size()>=8) break;
            }
            if (names.size()>=8) break;
        }
        if (names.isEmpty()) return;
        StringBuilder text = new StringBuilder();
        for (String n : names) {
            if (text.length()>0) text.append(", ");
            text.append(n);
        }
        if ("writers".equals(field)) m.setAuthor(text.toString());
        else m.setArtist(text.toString());
    }
    static String rating(JsonObject r) {
        int count = r.getInt("rating_count",0);
        if (count<=0 || r.get("average")==null || !r.get("average").isNumber()) return "";
        double score = r.get("average").asDouble()/2;
        if (score<0 || score>5) return "";
        return String.format(Locale.FRANCE,"\nNote des lecteurs : %.1f/5 (%d %s)",score,count,count==1?"note":"notes");
    }
    static SManga details(JsonObject p, String rating) {
        SManga m;
        JsonArray issues;
        StringBuilder d = new StringBuilder();
        if (p.get("edition")!=null) {
            JsonObject e = p.get("edition").asObject();
            m = album(e);
            issues = array(p,"sommaire");
            d.append("Album VF");
            if (!str(p,"publisher").isEmpty()) d.append(" · ").append(str(p,"publisher"));
            if (!str(e,"release_date").isEmpty()) d.append("\nParution : ").append(str(e,"release_date"));
            if (!str(e,"isbn").isEmpty()) d.append("\nISBN : ").append(str(e,"isbn"));
            if (e.get("page_count")!=null && e.get("page_count").isNumber()) d.append("\nPages annoncées : ").append(e.get("page_count"));
            d.append(rating);
            if (!str(e,"description").isEmpty()) d.append("\n\n").append(str(e,"description"));
            for (JsonValue label : array(e,"labels")) if (label.isString()) d.append("\n• ").append(label.asString());
        } else {
            if (p.get("serieInfo")==null) throw error("Série introuvable.");
            issues = array(p,"serieIssues");
            List<JsonObject> albums = editions(p);
            String cover = albums.isEmpty() ? "" : "french-editions/" + id(str(albums.get(0),"id"));
            m = card("/serie/" + id(str(p,"serieId")), seriesTitle(p.get("serieInfo").asObject()), cover);
            d.append("Série · ").append(issues.size()).append(" numéros répertoriés · ")
                .append(albums.size()).append(" albums VF en ligne.\n")
                .append("Les numéros sont extraits des sommaires. Recherchez le titre de l’album pour lire l’intégrale de cette édition.");
            for (int i=0;i<Math.min(6,albums.size());i++) d.append("\n• ").append(str(albums.get(i),"french_title"));
        }
        credits(m,issues,"writers");
        credits(m,issues,"pencillers");
        m.setDescription(d.toString());
        m.setInitialized(true);
        return m;
    }

    // Only align parallel arrays when the site supplies a complete, increasing table.
    static boolean indexed(JsonObject e) {
        JsonArray ids = array(e,"issue_ids"), pages = array(e,"table_content");
        if (ids.isEmpty() || pages.size()!=ids.size()) return false;
        int previous = 0;
        Set<String> seen = new HashSet<>();
        for (int i=0;i<ids.size();i++) {
            if (!ids.get(i).isString() || !seen.add(ids.get(i).asString())) return false;
            JsonValue v = pages.get(i);
            if (!v.isNumber() || v.asDouble()!=Math.floor(v.asDouble()) || v.asDouble()>Integer.MAX_VALUE ||
                    v.asInt()<=previous) return false;
            previous = v.asInt();
        }
        return true;
    }
    static SChapter chapter(JsonObject e, String issue, String title, float number) {
        SChapter ch = SChapter.Companion.create();
        ch.setUrl("/comics/"+id(str(e,"id"))+(issue.isEmpty()?"":"#"+id(issue)));
        ch.setName(title);
        ch.setChapter_number(number);
        return ch;
    }
    static List<SChapter> chapters(JsonObject p) {
        List<SChapter> result = new ArrayList<>();
        if (p.get("edition")!=null) {
            JsonObject e = p.get("edition").asObject();
            if (!readable(e)) throw error("Aucune lecture VF publique pour cette édition.");
            result.add(chapter(e,"","Album complet · "+str(e,"french_title"),1));
            return result;
        }
        Map<String,JsonObject> byIssue = new HashMap<>();
        Map<String,JsonObject> fallback = new HashMap<>();
        for (JsonObject e : editions(p)) {
            Map<String,JsonObject> target = indexed(e) ? byIssue : fallback;
            for (JsonValue v : array(e,"issue_ids")) {
                if (v.isString() && !target.containsKey(v.asString())) target.put(v.asString(),e);
            }
        }
        Set<String> emitted = new HashSet<>();
        for (JsonValue v : array(p,"serieIssues")) {
            JsonObject issue = v.asObject();
            String key = str(issue,"id"), title = str(issue,"title");
            JsonObject e = byIssue.get(key);
            if (e!=null && emitted.add("i:"+key)) {
                Matcher match = ISSUE.matcher(title);
                float number = match.find() ? Float.parseFloat(match.group(1)) : -1f;
                result.add(chapter(e,key,title+" · "+str(e,"french_title"),number));
            } else if (e==null && fallback.containsKey(key)) {
                e = fallback.get(key);
                if (emitted.add("a:"+str(e,"id"))) result.add(chapter(e,"","Album complet · "+str(e,"french_title"),-1f));
            }
        }
        if (result.isEmpty()) throw error("Aucun numéro VF accessible. Essayez le titre de l’album.");
        Collections.reverse(result); // Host expects newest first.
        return result;
    }
}
