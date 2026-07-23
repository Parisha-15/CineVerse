package com.moviebooking.model;

import java.util.Date;
import java.util.Objects;

public class Movie {
    private final int movieId;
    private final String title;
    private final String genre;
    private final int duration;
    private final String language;
    private final Date releaseDate;
    private final String director;
    private final double rating;

    public Movie(int movieId, String title, String genre, int duration,
                 String language, Date releaseDate, String director, double rating) {
        if (duration <= 0) throw new IllegalArgumentException("Duration must be positive");
        if (rating < 0 || rating > 10) throw new IllegalArgumentException("Rating must be between 0 and 10");

        this.movieId = movieId;
        this.title = Objects.requireNonNull(title, "Title cannot be null");
        this.genre = Objects.requireNonNull(genre, "Genre cannot be null");
        this.duration = duration;
        this.language = Objects.requireNonNull(language, "Language cannot be null");
        this.releaseDate = Objects.requireNonNull(releaseDate, "Release date cannot be null");
        this.director = Objects.requireNonNull(director, "Director cannot be null");
        this.rating = rating;
    }

    // Getters
    public int getMovieId() { return movieId; }
    public String getTitle() { return title; }
    public String getGenre() { return genre; }
    public int getDuration() { return duration; }
    public String getLanguage() { return language; }
    public Date getReleaseDate() { return releaseDate; }
    public String getDirector() { return director; }
    public double getRating() { return rating; }

    @Override
    public String toString() {
        return String.format("%s (%s, %d mins, Rating: %.1f)",
                title, genre, duration, rating);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Movie movie = (Movie) o;
        return movieId == movie.movieId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(movieId);
    }
}
