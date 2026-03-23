package com.example.moviedatabase;

import android.content.Context;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

/**
 * ViewHolder for a single movie card in the RecyclerView.
 * Binds title, year, genre, and poster image to the corresponding views.
 */
public class MovieViewHolder extends RecyclerView.ViewHolder {

    private final ImageView posterImageView;
    private final TextView titleTextView;
    private final TextView yearTextView;
    private final TextView genreTextView;

    public MovieViewHolder(@NonNull View itemView) {
        super(itemView);
        // Find views from item_movie.xml
        posterImageView = itemView.findViewById(R.id.posterImageView);
        titleTextView   = itemView.findViewById(R.id.titleTextView);
        yearTextView    = itemView.findViewById(R.id.yearTextView);
        genreTextView   = itemView.findViewById(R.id.genreTextView);
    }

    /**
     * Populates this ViewHolder's views with data from the given Movie object.
     * Shows placeholders for any missing or null data.
     *
     * @param movie The Movie whose data should be displayed.
     */
    public void bind(Movie movie) {
        if (movie == null) {
            // Defensive: should never happen, but guard anyway
            titleTextView.setText("Unknown Title");
            yearTextView.setText("Year: N/A");
            genreTextView.setText("Genre: N/A");
            posterImageView.setImageResource(R.drawable.ic_movie_placeholder);
            return;
        }

        // Title (Movie constructor guarantees non-null fallback)
        titleTextView.setText(movie.getTitle());

        // Year display ("N/A" when missing)
        yearTextView.setText("Year: " + movie.getYearDisplay());

        // Genre
        genreTextView.setText("Genre: " + movie.getGenre());

        // Poster: try to resolve a drawable by the resource name stored in the Movie
        setPosterImage(movie.getPosterResource());
    }

    /**
     * Attempts to resolve a drawable resource by name.
     * Falls back to the placeholder icon if the resource is null or not found.
     *
     * @param resourceName Drawable resource name (e.g. "poster_inception").
     */
    private void setPosterImage(String resourceName) {
        Context context = itemView.getContext();

        if (resourceName != null && !resourceName.trim().isEmpty()) {
            int resId = context.getResources().getIdentifier(
                    resourceName, "drawable", context.getPackageName());

            if (resId != 0) {
                posterImageView.setImageResource(resId);
                return;
            }
        }
        // Resource not found or name was null – show placeholder
        posterImageView.setImageResource(R.drawable.ic_movie_placeholder);
    }
}
