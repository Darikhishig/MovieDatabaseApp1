package com.example.moviedatabase;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

/**
 * Main entry point of the Movie Database App.
 * Sets up the RecyclerView, loads movie data from the JSON asset,
 * and handles any errors by showing user-friendly messages.
 */
public class MainActivity extends AppCompatActivity {

    private RecyclerView movieRecyclerView;
    private MovieAdapter adapter;
    private List<Movie> movies;
    private TextView errorTextView; // shown when data cannot be loaded

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        setupRecyclerView();
        loadMovieData();
    }

    /**
     * Initialises the RecyclerView with a LinearLayoutManager and an empty adapter.
     * The adapter is populated after data is loaded.
     */
    private void setupRecyclerView() {
        movieRecyclerView = findViewById(R.id.movieRecyclerView);
        errorTextView     = findViewById(R.id.errorTextView);

        movies  = new ArrayList<>();
        adapter = new MovieAdapter(movies);

        // Vertical scrolling list
        movieRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        movieRecyclerView.setAdapter(adapter);
    }

    /**
     * Loads movies from the local JSON asset file.
     * On success the adapter is updated; on failure an error message is shown.
     */
    private void loadMovieData() {
        try {
            List<Movie> loadedMovies = JsonUtils.loadMoviesFromJson(this);

            if (loadedMovies.isEmpty()) {
                // File parsed successfully but contained no valid entries
                showError("No movies found in the data file.");
            } else {
                // Hide error view, show the list
                errorTextView.setVisibility(View.GONE);
                movieRecyclerView.setVisibility(View.VISIBLE);
                adapter.updateMovies(loadedMovies);
            }

        } catch (MovieLoadException e) {
            // User-friendly message from our custom exception
            JsonUtils.handleJsonException(e);
            showError(e.getMessage());
        } catch (Exception e) {
            // Catch-all for any unexpected runtime errors
            JsonUtils.handleJsonException(e);
            showError("An unexpected error occurred while loading movies.");
        }
    }

    /**
     * Displays an error message to the user and hides the RecyclerView.
     *
     * @param message A user-readable description of the error.
     */
    private void showError(String message) {
        movieRecyclerView.setVisibility(View.GONE);
        errorTextView.setVisibility(View.VISIBLE);
        errorTextView.setText(message);

        // Also show a Toast for immediate feedback
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
}
