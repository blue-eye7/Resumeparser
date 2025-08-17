package com.Resumeparser.Resumeparser.controller;


import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:5173")
public class Resumeparser {
	
	private static final String[] COMMON_HEADINGS = {
		    "Education", "Experience", "Projects", "Certifications", "Achievements",
		    "Declaration", "Interests", "Work Experience", "Professional Experience"
		};

    @PostMapping("/parse-resume")
    public Map<String, Object> parseResume(@RequestParam("file") MultipartFile file) {
        Map<String, Object> result = new HashMap<>();

        try {
            String text = extractTextFromPDF(file);
            System.out.println(text);

            result.put("name", extractName(text));
            result.put("email", extractEmail(text));
            result.put("phone", extractPhone(text));
            result.put("location", extractLocation(text));
            result.put("skills", extractSkills(text));
            result.put("social_links", extractSocialLinks(text));

        } catch (Exception e) {
            result.put("error", e.getMessage());
        }

        return result;
    }

    private String extractTextFromPDF(MultipartFile file) throws IOException {
        try (PDDocument document = PDDocument.load(file.getInputStream())) {
            PDFTextStripper pdfStripper = new PDFTextStripper();
            return pdfStripper.getText(document);
        }
    }

    // Extract email
    private String extractEmail(String text) {
        Pattern emailPattern = Pattern.compile("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-z]{2,}");
        Matcher matcher = emailPattern.matcher(text);
        return matcher.find() ? matcher.group() : null;
    }

    // Extract phone
    private String extractPhone(String text) {
        Pattern phonePattern = Pattern.compile("\\+?\\d[\\d\\s-]{8,}\\d");
        Matcher matcher = phonePattern.matcher(text);
        return matcher.find() ? matcher.group() : null;
    }

    // Extract name (first non-empty line excluding email/phone)
    private String extractName(String text) {
        String[] lines = text.split("\\r?\\n");
        for (String line : lines) {
            line = line.trim();
            if (!line.isEmpty() && !line.toLowerCase().contains("phone") && !line.toLowerCase().contains("email")) {
                return line;
            }
        }
        return null;
    }

    // Extract location (flexible pattern)
    private String extractLocation(String text) {
        Pattern locationPattern = Pattern.compile("(?i)(Location|Loc|Place|City)[:\\s]+([A-Za-z ,]+)");
        Matcher matcher = locationPattern.matcher(text);
        return matcher.find() ? matcher.group(2).trim() : null;
    }

    // Extract skills until next heading
    private List<String> extractSkills(String text) {
        Pattern skillsHeaderPattern = Pattern.compile("(?i)(Technical Skills|Skills|Technologies)[:\\s]*\\n?");
        Matcher headerMatcher = skillsHeaderPattern.matcher(text);

        if (headerMatcher.find()) {
            int startIndex = headerMatcher.end();
            String remainingText = text.substring(startIndex);

            // Find the position of the nearest next heading
            int endIndex = remainingText.length(); // default to end of text
            for (String heading : COMMON_HEADINGS) {
                Pattern headingPattern = Pattern.compile("(?i)\\b" + heading + "\\b");
                Matcher headingMatcher = headingPattern.matcher(remainingText);
                if (headingMatcher.find()) {
                    endIndex = Math.min(endIndex, headingMatcher.start());
                }
            }

            String skillsBlock = remainingText.substring(0, endIndex);

            // Split by commas, semicolons, or new lines
            return Arrays.stream(skillsBlock.split("[,:-;\\n]"))
                         .map(String::trim)
                         .filter(s -> !s.isEmpty())
                         .toList();
        }

        return Collections.emptyList();
    }


    // Extract social links
    private Map<String, String> extractSocialLinks(String text) {
        Map<String, String> links = new HashMap<>();
        Pattern urlPattern = Pattern.compile("(https?://\\S+|www\\.\\S+)");
        Matcher matcher = urlPattern.matcher(text);

        while (matcher.find()) {
            String url = matcher.group();
            if (url.contains("linkedin")) links.put("linkedin", url);
            else if (url.contains("github")) links.put("github", url);
            else if (url.contains("docker")) links.put("dockerhub", url);
        }
        return links;
    }
}
