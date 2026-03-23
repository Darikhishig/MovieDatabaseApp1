package com.example.moviedatabase;

/**
 * Movie model class representing a single movie entry.
 * Includes null/validation checks for all fields.
 */
public class Movie {

    private String title;
    private Integer year;
    private String genre;
    private String posterResource; // drawable resource name or URL

    /**
     * Constructor with all fields. Validates inputs and substitutes
     * sensible defaults for null or invalid values.
     */
    public Movie(String title, Integer year, String genre, String posterResource) {
        // Validate and set title
        if (title == null || title.trim().isEmpty()) {
            this.title = "Unknown Title";
        } else {
            this.title = title.trim();
        }

        // Validate year: must be a reasonable 4-digit movie year
        if (year == null || year < 1888 || year > 2100) {
            this.year = null; // will be shown as "N/A" in UI
        } else {
            this.year = year;
        }

        // Validate genre
        if (genre == null || genre.trim().isEmpty()) {
            this.genre = "Unknown Genre";
        } else {
            this.genre = genre.trim();
        }

        // Poster resource may be null – UI will show a placeholder
        this.posterResource = posterResource;
    }

    // ---------- Getters ----------

    public String getTitle() {
        return title;
    }

    public Integer getYear() {
        return year;
    }

    /**
     * Returns year as a display string. Shows "N/A" when year is missing.
     */
    public String getYearDisplay() {
        return (year != null) ? String.valueOf(year) : "N/A";
    }

    public String getGenre() {
        return genre;
    }

    public String getPosterResource() {
        return posterResource;
    }

    // ---------- Setters ----------

    public void setTitle(String title) {
        if (title != null && !title.trim().isEmpty()) {
            this.title = title.trim();
        }
    }

    public void setYear(Integer year) {
        if (year != null && year >= 1888 && year <= 2100) {
            this.year = year;
        }
    }

    public void setGenre(String genre) {
        if (genre != null && !genre.trim().isEmpty()) {
            this.genre = genre.trim();
        }
    }

    public void setPosterResource(String posterResource) {
        this.posterResource = posterResource;
    }

    @Override
    public String toString() {
        return "Movie{title='" + title + "', year=" + year +
                ", genre='" + genre + "', poster='" + posterResource + "'}";
    }
}
