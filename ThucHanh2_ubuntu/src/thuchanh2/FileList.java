package thuchanh2;

import java.io.File;
import java.io.FileFilter;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/** Bai 2.1: liet ke ten cac file va thu muc bang File.listFiles(FileFilter). */
public final class FileList {

    private FileList() {
    }

    public static boolean laThuMuc(String duongDan) {
        return duongDan != null && !duongDan.trim().isEmpty()
                && new File(duongDan.trim()).isDirectory();
    }

    public static List<String> lietKe(String duongDan, String locator) {
        File dir = new File(duongDan == null ? "" : duongDan.trim());
        String loc = locator == null ? "" : locator.trim();
        FileFilter filter = f -> loc.isEmpty() || f.getName().contains(loc);
        File[] files = dir.listFiles(filter);
        if (files == null) {
            return Arrays.asList();
        }
        return Arrays.stream(files)
                .map(File::getName)
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .collect(Collectors.toList());
    }
}
