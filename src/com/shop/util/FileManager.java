
package com.shop.util;

import java.io.File;

public class FileManager {

    private static final String DATA_FOLDER = "shop_data";

    public static void createDataFolder() {

        File folder = new File(DATA_FOLDER);

        if (!folder.exists()) {

            if (folder.mkdirs()) {
                System.out.println("Data folder created successfully!");
            } else {
                System.out.println("Unable to create data folder!");
            }

        } else {
            System.out.println("Data folder already exists.");
        }
    }
}
