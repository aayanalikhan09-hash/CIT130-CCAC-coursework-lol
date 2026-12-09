import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Organizer extends FileManager{
    //using extends to use pre-programmed functionality again without re-writing code
    //no delete perms for organizer
    //probably going to add ui elements to constructor later
    public Organizer(){
        super(3);
    }

    public void organizeWorkFiles(String pathnameDestination, ArrayList<WorkFile> workFiles) throws IOException {
        if (!localPermissions.contains("Move")) {
            System.out.println("Authorization: Failed - No move permission granted");
            return;
        }
        if (!localPermissions.contains("Write")) {
            System.out.println("Authorization: Failed - No write permission granted");
            return;
        }

        Finder.purgeFileUpdate(pathnameDestination, workFiles);
        System.out.println("Files organized at: " + pathnameDestination);
    }

    //organize files in a given folder in alphabetical order -  i plan to add more sort order types for user's convenience
    public ArrayList<WorkFile> orgFilesAlphabetOrder(ArrayList<WorkFile> files){
        ArrayList<String> names = new ArrayList<>();

        for(WorkFile file : files){
             names.add(file.getFileName());
        }
        Collections.sort(names);
        ArrayList<WorkFile> sortedWorkFiles = new ArrayList<>();
        for(String name : names){
            for(WorkFile sortFile : files){
                if(sortFile.getFileName().equals(name)){
                    sortedWorkFiles.add(sortFile);
                }
            }
        }
        return sortedWorkFiles;
    }
    public ArrayList<WorkFile> orgFilesLastModified(ArrayList<WorkFile> files){
        ArrayList<Long> modifyOrder = new ArrayList<>();

        for(WorkFile file : files){
            modifyOrder.add(file.getLastModified());
        }
        Collections.sort(modifyOrder);
        ArrayList<WorkFile> sortedWorkFiles = new ArrayList<>();
        for(Long edit : modifyOrder){
            for(WorkFile sortFile : files){
                if(sortFile.getLastModified() == edit){
                    sortedWorkFiles.add(sortFile);
                }
            }
        }

        return sortedWorkFiles;
    }

    @Override 
    public void moveFile(String pathNameCurrent, String pathNameEnd) throws IOException{
        //check if object has perms and then moves file to path and also has ability to rename file if wanted
            if (localPermissions.contains("Move")){
                System.out.println("Authorization: Successful");
                Files.move(Paths.get(pathNameCurrent), Paths.get(pathNameEnd));
            }else{
                System.out.println("Authorization: Failed - No move permission granted - Organizer");
            }
    }

    //unused because the file code replaces the files anyways, so it works out, but keeping it just in case future code might be able to utilize it
    @Override
    public void deleteFile(String pathName, boolean confirmed) throws IOException{
        if(localPermissions.contains("Delete")){
            //double checks for file deletion because deletion is permanent
            System.out.println("Authorization: Successful");
            if(confirmed){
                System.out.println("File Deleted");
                Files.delete(Paths.get(pathName)); 
            }else{
                System.out.println("File not deleted");
            }
        }else{
            System.out.println("Authorization: Failed - No delete permission granted - Organizer");
        }
    }

    @Override
    public List<String> readFile(String pathName) throws IOException{
        if(localPermissions.contains("Read")){
            System.out.println("Authorization: Successful");
            return Files.readAllLines(Path.of(pathName));
        }else{
            System.out.println("Authorization: Failed - No read permission granted - Organizer");
            List<String> tempList = new ArrayList<>();
            return tempList;
        }
    }

    @Override
    public void updateObjectDatabase(java.sql.Connection conn) throws java.sql.SQLException {
        String permsSummary = "Permissions: " + String.join(", ", localPermissions);
        DatabaseFileManagement.insertRecord(
                conn,
                "Organizer",
                3,
                "File Organizer",
                null,
                null,
                permsSummary
        );
    }
}
