package tr.alperendemir.headDatabase.database;

import org.h2.tools.RunScript;
import tr.alperendemir.headDatabase.model.Head;

import java.io.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Embedded H2 file DB. Imports the seed once; the plugin is offline afterwards. */
public class HeadStore implements AutoCloseable {

    private final Connection connection;

    public HeadStore(File dataFolder, InputStream seed) throws SQLException, IOException {
        if (!dataFolder.exists() && !dataFolder.mkdirs()) {
            throw new IOException("Could not create data folder " + dataFolder);
        }
        // H2 appends ".mv.db" to the name in the URL, so use the bare name
        // "heads" (file: heads.mv.db). Passing "heads.mv.db" would create
        // heads.mv.db.mv.db and the fresh-check below would never see it,
        // re-importing the seed (duplicate PKs) on every enable/reload.
        File dbFile = new File(dataFolder, "heads.mv.db");
        boolean fresh = !dbFile.exists();
        loadDriver();
        connection = DriverManager.getConnection(
                "jdbc:h2:file:" + new File(dataFolder, "heads").getAbsolutePath() + ";AUTO_SERVER=TRUE", "sa", "");
        if (fresh && seed != null) {
            try (Reader reader = new InputStreamReader(seed)) {
                RunScript.execute(connection, reader);
            }
            try (PreparedStatement ps = connection.prepareStatement(
                    "MERGE INTO meta(\"key\", \"value\") KEY(\"key\") VALUES('seed_version', '1')")) {
                ps.executeUpdate();
            }
        }
    }

    /**
     * Registers the H2 driver with DriverManager. The shipped jar relocates
     * {@code org.h2} under {@code shaded.h2} and Shadow does not rewrite the
     * {@code META-INF/services/java.sql.Driver} entry, so ServiceLoader alone
     * finds no driver at runtime ("No suitable driver found"). Loading the
     * class explicitly runs its static registration. Tests use the unshaded
     * H2 on the test classpath, hence the fallback.
     */
    private static void loadDriver() {
        for (String className : List.of(
                "tr.alperendemir.headDatabase.shaded.h2.Driver", "org.h2.Driver")) {
            try {
                Class.forName(className);
                return;
            } catch (ClassNotFoundException ignored) {
                // try the next candidate
            }
        }
    }

    public List<Head> loadAll() throws SQLException {
        List<Head> heads = new ArrayList<>();
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT id, source, category, name, uuid, \"value\", player_name, tags FROM head ORDER BY id")) {
            while (rs.next()) {
                String tags = rs.getString("tags");
                List<String> tagList = tags == null || tags.isBlank()
                        ? List.of()
                        : List.of(tags.split(","));
                heads.add(new Head(
                        rs.getInt("id"),
                        rs.getString("source"),
                        rs.getString("category"),
                        rs.getString("name"),
                        rs.getString("uuid"),
                        rs.getString("value"),
                        rs.getString("player_name"),
                        tagList));
            }
        }
        return heads;
    }

    @Override
    public void close() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            connection.close();
        }
    }
}
