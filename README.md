# DROBE Backend

Backend service for the DROBE mobile application.

This MVP now supports:

- Google sign-in for Flutter clients via backend token verification
- App-owned JWT access tokens plus refresh tokens
- Private user-scoped garments and outfits
- Local-disk media storage for development
- Cloudinary-powered background removal with processed assets stored back on local disk

## Architecture

```mermaid
flowchart TD
    A[Flutter Mobile App] -->|Google Sign-In| B[Google Identity]
    A -->|POST /api/auth/google with Google ID token| C[Spring Boot Backend]
    C -->|Verify ID token| B
    C -->|Issue access JWT + refresh token| A

    A -->|Bearer access token| D[Protected APIs]
    D --> E[(MySQL)]

    A -->|Upload garment/outfit image| D
    D --> F[Local Storage<br/>original image]
    D --> G[Cloudinary<br/>background removal]
    G --> D
    D --> H[Local Storage<br/>processed image]
    D --> E

    A -->|GET /api/media/{id}/original or /processed| D
    D --> F
    D --> H
```

## Request Flow

1. Flutter signs the user in with Google and obtains an ID token.
2. Flutter calls `POST /api/auth/google`.
3. The backend verifies the Google token, creates or updates a local `users` row, and returns:
   - access token
   - refresh token
   - local user id
4. All garment, outfit, and media endpoints require the backend access token.
5. On upload, the backend stores the original locally, runs background removal through Cloudinary, stores the processed version locally, and records both assets in MySQL.

## Core Domain Model

- `users`: local identity mapped to Google `sub`
- `refresh_tokens`: hashed refresh tokens for mobile sessions
- `media_assets`: original and processed file locations plus processing status
- `garments`: user-owned garment records
- `outfits`: user-owned outfit records

## API Surface

### Auth

- `POST /api/auth/google`
- `POST /api/auth/refresh`
- `POST /api/auth/logout`
- `GET /api/auth/me`

### Domain

- `POST /api/garments`
- `GET /api/garments`
- `DELETE /api/garments/{id}`
- `POST /api/outfits`
- `GET /api/outfits`
- `DELETE /api/outfits/{id}`
- `GET /api/media/{id}/original`
- `GET /api/media/{id}/processed`

## Configuration

Local development uses the `localhost` Spring profile.

Relevant environment variables:

- `GOOGLE_CLIENT_IDS`
- `APP_JWT_SECRET`
- `APP_BASE_URL`
- `APP_UPLOAD_DIR`
- `CLOUDINARY_ENABLED`
- `CLOUDINARY_CLOUD_NAME`
- `CLOUDINARY_API_KEY`
- `CLOUDINARY_API_SECRET`
- `CLOUDINARY_FOLDER`

Notes:

- `GOOGLE_CLIENT_IDS` can contain one or more client IDs. If you have multiple mobile client IDs, provide them as a comma-separated list.
- `APP_JWT_SECRET` must be a base64-encoded secret.
- If `CLOUDINARY_ENABLED=false`, uploads still work and processed media will be marked as skipped.

## Development Note

This project still uses `spring.jpa.hibernate.ddl-auto=update` for local iteration. Because the auth and media model changed substantially, resetting the local database may be the simplest path if you have incompatible old development data.
