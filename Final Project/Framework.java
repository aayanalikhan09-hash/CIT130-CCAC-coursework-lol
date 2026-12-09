import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

abstract public class Framework {
    private Integer hierarchy;
    protected static final ArrayList<String> permissions = new ArrayList<>(List.of("Read","Write","Move","Delete"));
    protected ArrayList<String> localPermissions = new ArrayList<>();

    abstract public void moveFile(String pathNameCurrent, String pathNameEnd) throws IOException;

    abstract public void deleteFile(String pathName, boolean confirmed) throws IOException;

    abstract public List<String> readFile(String pathName) throws IOException;

    abstract public void updateObjectDatabase(Connection conn) throws SQLException;
}
