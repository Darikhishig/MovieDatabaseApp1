package com.example.moviedatabase;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

/**
 * RecyclerView Adapter for displaying a list of Movie objects.
 * Each item is inflated from item_movie.xml and bound via MovieViewHolder.
 */
public class MovieAdapter extends RecyclerView.Adapter<MovieViewHolder> {

    private List<Movie> movies;

    /**
     * @param movies Initial list of movies to display. May be empty but not null.
     */
    public MovieAdapter(List<Movie> movies) {
        this.movies = (movies != null) ? movies : new ArrayList<>();
    }

    /**
     * Inflates the item layout and creates a ViewHolder.
     */
    @NonNull
    @Override
    public MovieViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        Context context = parent.getContext();
        View itemView = LayoutInflater.from(context)
                .inflate(R.layout.item_movie, parent, false);
        return new MovieViewHolder(itemView);
    }

    /**
     * Binds data from the movie at position to the ViewHolder.
     */
    @Override
    public void onBindViewHolder(@NonNull MovieViewHolder holder, int position) {
        Movie movie = movies.get(position);
        holder.bind(movie);
    }

    /**
     * Returns total number of movies in the list.
     */
    @Override
    public int getItemCount() {
        return movies.size();
    }

    /**
     * Replaces the current movie list and notifies the adapter to refresh the UI.
     *
     * @param newMovies New list of movies to display.
     */
    public void updateMovies(List<Movie> newMovies) {
        this.movies = (newMovies != null) ? newMovies : new ArrayList<>();
        notifyDataSetChanged();
    }
}
