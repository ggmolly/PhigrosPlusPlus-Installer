package sh.molly.phigrosplusplus.installer;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.json.JSONArray;
import org.json.JSONException;

/**
 * the latest Phigros++ release of a channel, from the manifest mod/scripts/release.sh signs with the release key: its
 * version, the game versions it runs on and the files to patch them with
 */
final class Release {
    // what a release needs of its installer, the number its manifest starts with: 2 is an app opened by phigrospp://
    // links, 3 has discord's sdk
    private static final int FORMAT = 3;
    private static final String RELEASES = "https://github.com/ggmolly/PhigrosPlusPlus/releases/";
    // github's latest release is never a pre-release, so betas are found in the newest releases, as the game does
    private static final String NEWEST = "https://api.github.com/repos/ggmolly/PhigrosPlusPlus/releases?per_page=10";
    static final String INSTALLER = "https://github.com/ggmolly/PhigrosPlusPlus-Installer/releases/latest";
    final String version;
    final int nativeVersion; // mod/phigrospp/NATIVE: a release with the same one only changes lua, updated in game
    final List<String> games;
    private final Map<String, String> fields; // "<sha256> <size>" of each file, by its manifest line
    private final String download; // where the release's files are

    private Release(Map<String, String> fields, String download) {
        this.fields = fields;
        this.download = download;
        version = fields.get("version");
        nativeVersion = Integer.parseInt(fields.get("native"));
        games = Arrays.asList(fields.get("games").split(" "));
    }

    static Release fetch(byte[] key, boolean beta) throws IOException {
        String download = beta ? RELEASES + "download/" + newest() + "/" : RELEASES + "latest/download/";
        byte[] signed = get(download + "phigrospp.installer", 1 << 16);
        byte[] message = Arrays.copyOfRange(signed, 64, signed.length);
        if (!Ed25519.verify(key, message, Arrays.copyOf(signed, 64))) throw new IOException("the release isn't signed by the release key");
        String[] lines = new String(message, StandardCharsets.UTF_8).split("\n");
        if (!lines[0].matches("phigros\\+\\+ installer [1-" + FORMAT + "]")) throw new IOException("the release is for a newer installer");
        Map<String, String> fields = new HashMap<>();
        for (String line : lines) fields.put(line.substring(0, Math.max(line.indexOf(' '), 0)), line.substring(line.indexOf(' ') + 1));
        return new Release(fields, download);
    }

    /** the tag of the highest version among the newest releases, beta or not */
    private static String newest() throws IOException {
        try {
            JSONArray releases = new JSONArray(new String(get(NEWEST, 1 << 22), StandardCharsets.UTF_8));
            String tag = null;
            for (int i = 0; i < releases.length(); i++) {
                String name = releases.getJSONObject(i).getString("tag_name");
                if (tag == null || newer(name.substring(1), tag.substring(1))) tag = name;
            }
            if (tag == null) throw new IOException(NEWEST + ": no release");
            return tag;
        } catch (JSONException e) {
            throw new IOException(NEWEST + ": " + e.getMessage());
        }
    }

    /** the release's files, discord's sdk none before format 3 */
    Apk.Payload payload() throws IOException {
        boolean sdk = fields.containsKey("sdk");
        return new Apk.Payload(file("libphigrospp.so", "lib"), sdk ? file("libdiscord_partner_sdk.so", "sdk") : null,
            sdk ? file("discord.dex", "dex") : null);
    }

    private byte[] file(String name, String field) throws IOException {
        String[] hash = fields.get(field).split(" ");
        long size = Long.parseLong(hash[1]);
        byte[] data = get(download + name, size);
        if (data.length != size || !sha256(data).equals(hash[0])) throw new IOException("the downloaded " + name + " isn't the release's");
        return data;
    }

    /** the installer's latest version: github redirects releases/latest to releases/tag/v<version>, no api needed */
    static String installer() throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(INSTALLER).openConnection();
        connection.setInstanceFollowRedirects(false);
        connection.setConnectTimeout(15000);
        connection.setReadTimeout(15000);
        try {
            String to = connection.getHeaderField("Location");
            if (to == null || !to.contains("/tag/v")) throw new IOException(INSTALLER + ": HTTP " + connection.getResponseCode());
            return to.substring(to.lastIndexOf("/tag/v") + 6);
        } finally {
            connection.disconnect();
        }
    }

    /** whether version a ("1.2.3", "1.3.0-beta.2") comes after b, a beta coming before its release */
    static boolean newer(String a, String b) {
        String[] x = a.split("-beta\\."), y = b.split("-beta\\.");
        String[] p = x[0].split("\\."), q = y[0].split("\\.");
        for (int i = 0; i < Math.max(p.length, q.length); i++) {
            int m = i < p.length ? Integer.parseInt(p[i]) : 0, n = i < q.length ? Integer.parseInt(q[i]) : 0;
            if (m != n) return m > n;
        }
        int s = x.length > 1 ? Integer.parseInt(x[1]) : Integer.MAX_VALUE;
        return s > (y.length > 1 ? Integer.parseInt(y[1]) : Integer.MAX_VALUE);
    }

    static String sha256(byte[] data) {
        try {
            StringBuilder hex = new StringBuilder();
            for (byte b : MessageDigest.getInstance("SHA-256").digest(data)) hex.append(String.format(Locale.ROOT, "%02x", b));
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    // github answers with a redirect to its file host, which HttpURLConnection follows as both are https
    private static byte[] get(String url, long max) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        connection.setConnectTimeout(15000);
        connection.setReadTimeout(30000);
        try {
            if (connection.getResponseCode() != 200) throw new IOException(url + ": HTTP " + connection.getResponseCode());
            try (InputStream in = connection.getInputStream()) {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buffer = new byte[1 << 16];
                for (int n; (n = in.read(buffer)) > 0; ) {
                    out.write(buffer, 0, n);
                    if (out.size() > max) throw new IOException(url + ": bigger than expected");
                }
                return out.toByteArray();
            }
        } finally {
            connection.disconnect();
        }
    }
}
