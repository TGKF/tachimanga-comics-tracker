package eu.kanade.tachiyomi.extension.fr.comicstracker;

import com.eclipsesource.json.*;
import eu.kanade.tachiyomi.source.model.Page;
import java.util.*;
import okhttp3.HttpUrl;
import okio.ByteString;
import static eu.kanade.tachiyomi.extension.fr.comicstracker.Catalog.*;

final class Reader {
    static String listUrl(String prefix) {
        String encoded = ByteString.encodeUtf8(prefix).base64Url().replace("=","");
        return SITE + "/api/r2-proxy/list?prefix64=" + encoded;
    }

    static final class Book {
        final String prefix;
        final List<String> keys = new ArrayList<>();
        final String query;

        Book(String prefix, String response, String query) {
            this.prefix = prefix;
            this.query = query;
            if (query!=null && (query.contains("#") || query.contains("\n") || query.contains("\r")))
                throw error("Paramètres de lecture invalides.");
            JsonValue root = Json.parse(response);
            if (!root.isArray()) throw error("Liste de pages non reconnue.");
            for (JsonValue item : root.asArray()) {
                if (!item.isString()) continue;
                String key = item.asString();
                if (!key.matches("(?i).+\\.(jpe?g|png|webp)$")) continue;
                if (!key.startsWith(prefix) || key.contains("\\") || key.contains("/../") ||
                        key.contains("/./") || key.contains("//")) throw error("Chemin de page invalide.");
                keys.add(key); // Reader order, including covers. Never sort filenames.
            }
            if (keys.isEmpty()) throw error("Aucune page disponible dans cet album.");
        }
        String image(String key) {
            HttpUrl.Builder builder = HttpUrl.get(CDN).newBuilder();
            for (String segment : key.split("/")) builder.addPathSegment(segment);
            if (query!=null && !query.isEmpty()) builder.encodedQuery(query);
            return builder.build().toString();
        }
        List<Page> pages(JsonObject e, String issue, String chapter) {
            int from = 0, to = keys.size();
            if (issue!=null && !issue.isEmpty()) {
                if (!indexed(e)) throw error("Sommaire modifié. Actualisez la série ou ouvrez l’album.");
                JsonArray ids = array(e,"issue_ids"), table = array(e,"table_content");
                int i = ids.values().indexOf(Json.value(issue));
                if (i<0) throw error("Numéro absent de cette édition. Actualisez la série.");
                from = table.get(i).asInt()-1;
                if (i+1<table.size()) to = table.get(i+1).asInt()-1;
                if (from>=to || to>keys.size()) throw error("Sommaire hors limites. Ouvrez l’album complet.");
            }
            List<Page> pages = new ArrayList<>();
            // Some editions nest images under a second folder. Preserve the true list prefix.
            String pageUrl = chapter.split("#")[0]+"#"+ByteString.encodeUtf8(prefix).base64Url();
            for (int i=from;i<to;i++) pages.add(new Page(i-from,pageUrl,image(keys.get(i)),null));
            return pages;
        }
    }
}
