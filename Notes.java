import android.content.Context;
import java.io.*;
import java.util.*;
import org.json.*;

// Offline search over assets/notes.json. Add your app's "package ...;" line at the top.
public class Notes {
    private static final Set<String> SKIP = new HashSet<>(Arrays.asList(
        "what","is","are","the","a","an","of","in","and","explain","define","about","tell","me",
        "jarvis","kya","hai","hota","batao","samjhao","ke","ka","ki","write","note","on"));

    private static List<String> words(String s) {
        List<String> w = new ArrayList<>();
        for (String x : s.toLowerCase(Locale.US).split("[^a-z0-9]+"))
            if (x.length() > 1 && !SKIP.contains(x))
                w.add(x.length() > 3 && x.endsWith("s") ? x.substring(0, x.length() - 1) : x);
        return w;
    }

    /** Returns the best matching note, or null if nothing matches. */
    public static String answer(Context c, String question) {
        try (InputStream in = c.getAssets().open("notes.json")) {
            ByteArrayOutputStream o = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            for (int n; (n = in.read(buf)) > 0; ) o.write(buf, 0, n);
            JSONArray all = new JSONArray(o.toString("UTF-8"));
            List<String> q = words(question);
            if (q.isEmpty()) return null;
            JSONObject best = null;
            int top = 0;
            for (int i = 0; i < all.length(); i++) {
                JSONObject e = all.getJSONObject(i);
                Set<String> title = new HashSet<>(words(e.getString("q")));
                Set<String> body = new HashSet<>(words(e.getString("a")));
                int score = 0;
                for (String w : q) score += title.contains(w) ? 10 : body.contains(w) ? 1 : 0;
                if (score > top) { top = score; best = e; }
            }
            if (top < Math.min(10, q.size() * 2)) return null;
            return best.getString("q") + " (" + best.getString("source") + ")\n\n" + best.getString("a");
        } catch (IOException | JSONException e) {
            return null;
        }
    }
}
