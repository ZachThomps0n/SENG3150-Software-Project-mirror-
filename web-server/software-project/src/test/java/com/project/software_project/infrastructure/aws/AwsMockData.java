package com.project.software_project.infrastructure.aws;

import java.nio.file.Path;
import java.nio.file.Paths;

public class AwsMockData {

    public static Path samplePdf() throws Exception {
        return Paths.get(
                AwsMockData.class
                        .getClassLoader()
                        .getResource("test_files/sample.pdf")
                        .toURI());
    }

    public static String sampleFileKey() {
        return "course/sample.pdf";
    }

    public static String sampleGetUrl() {
        return "http://test-s3/sample.pdf";
    }

    public static String samplePutUrl() {
        return "http://test-s3/upload/sample.pdf";
    }
}
