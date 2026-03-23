package com.example.moviedatabase;

import android.content.Context;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

/**
 * Utility class for reading and parsing the local movie_data.json asset file.
 * Handles file-not-found, JSON parse errors, missing/invalid fields gracefully.
 */
public class JsonUtils {

    private static final String TAG = "JsonUtils";
    private static final String JSON_FILE = "movie_data.json";

    /**
     * Loads movies from the bundled assets/movie_data.json file.
     *
     * @param context Application context used to open assets.
     * @return List of Movie objects parsed from the file.
     *         Returns an empty list on any error (errors are logged).
     * @throws MovieLoadException wraps low-level errors with a user-friendly message.
     */
    public static List<Movie> loadMoviesFromJson(Context context) throws MovieLoadException {
        if (context == null) {
            throw new MovieLoadException("Context is null – cannot load movies.");
        }

        String jsonString;
        try {
            jsonString = readAssetFile(context, JSON_FILE);
        } catch (FileNotFoundException e) {
            // Specific message for missing file
            throw new MovieLoadException(
                    "Movie data file not found. Please reinstall the app.", e);
        } catch (IOException e) {
            throw new MovieLoadException(
                    "Could not read movie data file: " + e.getMessage(), e);
        }

        return parseMovies(jsonString);
    }

    /**
     * Reads a text file from the app's assets folder.
     */
    private static String readAssetFile(Context context, String fileName)
            throws IOException {
        InputStream inputStream;
        try {
            inputStream = context.getAssets().open(fileName);
        } catch (IOException e) {
            // Distinguish "not found" from other IO issues
            throw new FileNotFoundException("Asset not found: " + fileName);
        }

        StringBuilder builder = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
            String line;
            while ((line = reader.readLine()) != null) {
                builder.append(line);
            }
        }
        return builder.toString();
    }

    /**
     * Parses a JSON string into a list of Movie objects.
     * Individual malformed entries are skipped and logged; the rest are returned.
     *
     * @throws MovieLoadException if the top-level JSON structure is invalid.
     */
    private static List<Movie> parseMovies(String jsonString) throws MovieLoadException {
        List<Movie> movies = new ArrayList<>();

        if (jsonString == null || jsonString.trim().isEmpty()) {
            throw new MovieLoadException("Movie data file is empty.");
        }

        JSONArray jsonArray;
        try {
            // Expect a top-level JSON array
            jsonArray = new JSONArray(jsonString);
        } catch (JSONException e) {
            // Maybe it's wrapped in an object with a "movies" key
            try {
                JSONObject wrapper = new JSONObject(jsonString);
                if (wrapper.has("movies")) {
                    jsonArray = wrapper.getJSONArray("movies");
                } else {
                    throw new MovieLoadException(
                            "Invalid JSON format: expected an array of movies.", e);
                }
            } catch (JSONException inner) {
                throw new MovieLoadException(
                        "Could not parse movie data – invalid JSON format.", inner);
            }
        }

        // Iterate entries; skip (and log) any that are invalid
        for (int i = 0; i < jsonArray.length(); i++) {
            try {
                JSONObject obj = jsonArray.getJSONObject(i);
                Movie movie = parseMovieObject(obj, i);
                if (movie != null) {
                    movies.add(movie);
                }
            } catch (JSONException e) {
                // Entry at index i is not a valid JSON object – skip it
                Log.w(TAG, "Skipping entry at index " + i + ": " + e.getMessage());
            }
        }

        return movies;
    }

    /**
     * Converts a single JSONObject into a Movie.
     * Missing or invalid fields are replaced with defaults (handled by Movie constructor).
     *
     * @param obj   The JSON object representing one movie.
     * @param index Position in the array (for logging only).
     * @return A Movie instance, or null if the entry should be skipped entirely.
     */
    private static Movie parseMovieObject(JSONObject obj, int index) {
        // --- title ---
        String title = null;
        if (obj.has("title")) {
            try {
                title = obj.getString("title");
            } catch (JSONException e) {
                Log.w(TAG, "Entry " + index + ": invalid 'title' field – using default.");
            }
        } else {
            Log.w(TAG, "Entry " + index + ": missing 'title' field.");
        }

        // --- year ---
        Integer year = null;
        if (obj.has("year")) {
            try {
                // year might be stored as a string in some entries (intentional error in data)
                Object rawYear = obj.get("year");
                if (rawYear instanceof Integer) {
                    year = (Integer) rawYear;
                } else if (rawYear instanceof String) {
                    year = Integer.parseInt((String) rawYear);
                }
            } catch (JSONException | NumberFormatException e) {
                Log.w(TAG, "Entry " + index + ": invalid 'year' field – using N/A.");
            }
        } else {
            Log.w(TAG, "Entry " + index + ": missing 'year' field.");
        }

        // --- genre ---
        String genre = null;
        if (obj.has("genre")) {
            try {
                genre = obj.getString("genre");
            } catch (JSONException e) {
                Log.w(TAG, "Entry " + index + ": invalid 'genre' field – using default.");
            }
        } else {
            Log.w(TAG, "Entry " + index + ": missing 'genre' field.");
        }

        // --- posterResource ---
        String posterResource = null;
        if (obj.has("poster")) {
            try {
                posterResource = obj.getString("poster");
            } catch (JSONException e) {
                Log.w(TAG, "Entry " + index + ": invalid 'poster' field.");
            }
        }

        // Movie constructor handles null/invalid values internally
        return new Movie(title, year, genre, posterResource);
    }

    /**
     * Logs a JSON-related exception for diagnostic purposes.
     * Called from MainActivity when more context is available.
     */
    static void handleJsonException(Exception e) {
        Log.e(TAG, "JSON loading error: " + (e != null ? e.getMessage() : "unknown"), e);
    }
}
