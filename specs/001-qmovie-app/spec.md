# Feature Specification: QMovie Minimal Movie App

**Feature Branch**: `001-qmovie-app`  
**Created**: 2026-04-13  
**Status**: Draft  
**Input**: User description: "QMovie — a minimal Android movie app using TMDB API, designed to practice advanced Java/Android knowledge points including MVVM, Retrofit, RxJava, Room, thread pools, Handler, generics, design patterns, and memory management. 4 pages: home (now playing list), search (debounce + RxJava operators), detail (parallel requests via zip), favorites (Room + RxJava). Minimal UI with native widgets only."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Browse Now-Playing Movies (Priority: P1)

A user opens the app and immediately sees a list of currently playing movies. Each movie shows a poster thumbnail, title, and rating. The user can pull down to refresh the list and scroll to the bottom to load more movies.

**Why this priority**: This is the app's primary entry point and first impression. It establishes the core data flow (network request -> display) and validates the entire MVVM + Retrofit + RxJava stack end-to-end.

**Independent Test**: Can be fully tested by launching the app and verifying the movie list loads, refreshes, and paginates. Delivers immediate value as a standalone movie browser.

**Acceptance Scenarios**:

1. **Given** the app is launched for the first time, **When** the home screen appears, **Then** a list of currently playing movies is displayed with poster, title, and rating for each item
2. **Given** the home screen is showing movies, **When** the user pulls down to refresh, **Then** the list reloads with the latest data and a loading indicator is shown during the refresh
3. **Given** the home screen is showing the first page of movies, **When** the user scrolls to the bottom, **Then** the next page of movies is loaded and appended to the list
4. **Given** the device has no internet connection, **When** the user opens the app, **Then** a meaningful error message is displayed and cached data is shown if available

---

### User Story 2 - Search for Movies (Priority: P2)

A user navigates to the search tab and types a movie name. After a brief pause in typing, search results appear automatically. The results update as the user modifies their search query, and old requests are cancelled when new input arrives.

**Why this priority**: Search is the second most common user action and exercises advanced RxJava operators (debounce, switchMap, filter, distinctUntilChanged) that are central learning objectives.

**Independent Test**: Can be tested by navigating to the search tab, typing a known movie title, and verifying results appear after a short delay without requiring a manual submit action.

**Acceptance Scenarios**:

1. **Given** the user is on the search screen, **When** they type "Inception" and pause for 300ms, **Then** search results for "Inception" are displayed
2. **Given** the user types "Incep" then immediately changes to "Avatar", **When** the debounce period elapses, **Then** only "Avatar" results are shown (the "Incep" request is cancelled)
3. **Given** the user clears the search field, **When** the field becomes empty, **Then** no search request is fired and the results area is cleared
4. **Given** the user types the same query twice without changing it, **When** the second input is detected, **Then** no duplicate request is sent

---

### User Story 3 - View Movie Details (Priority: P2)

A user taps on any movie (from home, search, or favorites) and sees the full details: large poster, title, overview text, a horizontal list of cast members, and a list of similar movies. All three pieces of data (details, cast, similar movies) load in parallel.

**Why this priority**: The detail screen exercises RxJava's zip operator for parallel requests and error-resilient composition, which are key advanced concepts.

**Independent Test**: Can be tested by tapping any movie from any list and verifying that movie details, cast, and similar movies all appear on one screen.

**Acceptance Scenarios**:

1. **Given** a user taps on a movie from any list, **When** the detail screen loads, **Then** the movie's poster, title, and overview are displayed
2. **Given** the detail screen is loading, **When** all three requests (details, cast, similar) complete, **Then** cast members are shown in a horizontal scrollable list and similar movies appear below
3. **Given** the cast request fails but details and similar movies succeed, **When** the detail screen renders, **Then** the cast section shows a graceful fallback message while the rest of the screen displays normally
4. **Given** the user is on a detail screen, **When** they tap the favorite button, **Then** the movie is saved to local favorites and the button state updates to reflect "favorited"

---

### User Story 4 - Manage Favorite Movies (Priority: P3)

A user navigates to the favorites tab and sees all movies they have previously marked as favorites. The list updates in real-time when favorites are added or removed from the detail screen. The user can remove a favorite by swiping an item to the left.

**Why this priority**: Favorites exercises Room database integration with RxJava (Flowable for real-time observation, Completable for writes) and is the persistence layer of the app.

**Independent Test**: Can be tested by favoriting a movie from the detail screen, navigating to the favorites tab, verifying it appears, then swiping to delete and verifying removal.

**Acceptance Scenarios**:

1. **Given** the user has previously favorited movies, **When** they navigate to the favorites tab, **Then** all favorited movies are displayed in a list
2. **Given** the favorites tab is visible, **When** the user favorites a new movie from the detail screen and returns, **Then** the new movie appears in the favorites list automatically without manual refresh
3. **Given** the favorites list has items, **When** the user swipes a movie to the left, **Then** the movie is removed from favorites and disappears from the list
4. **Given** the user has no favorites, **When** they navigate to the favorites tab, **Then** an empty state message is displayed

---

### Edge Cases

- What happens when the TMDB API rate limit is exceeded? The app displays a user-friendly error message with a manual retry button. No automatic retry is attempted.
- What happens when the device loses connectivity mid-request? In-progress requests should fail gracefully with an error state, not crash.
- What happens when a movie has no poster image? A placeholder image should be shown.
- What happens when the user rapidly taps between movies? Previous detail screen data loads should be cancelled to prevent data from wrong movies appearing.
- What happens when the local database is corrupted or inaccessible? The favorites feature should degrade gracefully with an error message.

## Clarifications

### Session 2026-04-13

- Q: When TMDB API returns errors (429 rate limit, 5xx), what retry strategy should the app use? → A: No automatic retry. Display a user-friendly error message with a manual refresh/retry button.
- Q: Should the local favorites database have a capacity limit? → A: Yes, limit to 500 movies. When the limit is reached, inform the user and prevent adding more until existing favorites are removed.
- Q: How long should cached data be retained and what happens when cache expires? → A: Cache expires after 24 hours. After expiration, prioritize loading from network. If network is unavailable, display stale cache data with a visible "data may be outdated" indicator.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: System MUST fetch and display a paginated list of currently playing movies from TMDB API
- **FR-002**: System MUST support pull-to-refresh to reload the movie list from the network
- **FR-003**: System MUST support infinite scroll pagination, loading the next page when the user reaches the bottom
- **FR-004**: System MUST provide a search screen where typing triggers an automatic search after a 300ms debounce period
- **FR-005**: System MUST cancel previous search requests when new input arrives (switchMap behavior)
- **FR-006**: System MUST not send duplicate requests for identical consecutive search queries
- **FR-007**: System MUST display movie detail information including poster, title, and overview
- **FR-008**: System MUST fetch movie details, cast, and similar movies in parallel on the detail screen
- **FR-009**: System MUST handle partial failures on the detail screen gracefully (one request failing does not block others)
- **FR-010**: System MUST allow users to mark/unmark movies as favorites from the detail screen
- **FR-011**: System MUST persist favorite movies in a local database that survives app restarts, with a maximum capacity of 500 favorites
- **FR-018**: System MUST inform the user when the 500-favorite limit is reached and prevent adding more until existing favorites are removed
- **FR-012**: System MUST display the favorites list with real-time updates when favorites change
- **FR-013**: System MUST support swipe-to-delete for removing favorites
- **FR-014**: System MUST display appropriate loading indicators during network requests
- **FR-015**: System MUST display meaningful error messages when network requests fail
- **FR-016**: System MUST provide offline caching with a 24-hour expiration policy. After expiration, the system prioritizes network loading; if the network is unavailable, stale cached data is displayed with a visible "data may be outdated" indicator
- **FR-017**: System MUST properly cancel all asynchronous operations when their associated screen is destroyed

### Key Entities

- **Movie**: Represents a film. Key attributes: unique identifier, title, overview text, poster image path, rating score, release date
- **Cast Member**: Represents an actor/actress in a movie. Key attributes: name, character name, profile image path
- **Favorite Movie**: Represents a user's locally saved favorite. Key attributes: movie identifier, title, poster path, rating, date favorited. Relationship: derived from Movie, stored locally

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Users can browse and identify movies of interest within 5 seconds of launching the app
- **SC-002**: Search results appear within 1 second after the user stops typing
- **SC-003**: Movie detail screen displays all three data sections (info, cast, similar) within 3 seconds of tapping a movie
- **SC-004**: Favoriting or unfavoriting a movie is reflected in the favorites list within 1 second without manual refresh
- **SC-005**: The app remains responsive (no freezing or ANR) during all network operations
- **SC-006**: All previously loaded movie lists are accessible when the device is offline
- **SC-007**: No memory leaks occur when navigating between screens repeatedly (validated via leak detection tooling)
- **SC-008**: Removing a favorite via swipe completes instantly with visual feedback

## Assumptions

- Users have a TMDB API key configured in the app before use
- Users have a stable or intermittent internet connection; fully offline-first mode is not required but cached data should be available
- The app targets Android 9.0 (API 28) and above
- The app uses Java (not Kotlin) as the primary language
- TMDB API is available and returns data in the documented JSON format
- Movie posters and images are loaded via URL; the app does not store full images locally
- The app does not require user authentication or login functionality
- The primary purpose is educational (practicing advanced Java/Android patterns), so UI polish is intentionally minimal
- Only 5 TMDB API endpoints are used: now_playing, search/movie, movie/{id}, movie/{id}/credits, movie/{id}/similar
