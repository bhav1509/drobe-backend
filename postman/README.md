# Postman setup

Import this file into Postman:

- `drobe.postman_collection.json`

Set `googleIdToken` in the collection variables to a real Google `id_token`.

Run requests in this order:

1. `Auth / 1. Obtain Google ID Token`
2. `Auth / 2. Google Login`
3. `Auth / 5. Me`
4. `Auth / 3. Refresh Token`
5. `Auth / 4. Logout`
6. `Garments / 6. Create Garment`
7. `Garments / 7. List Garments`
8. `Garments / 8. Delete Garment`
9. `Outfits / 9. Create Outfit`
10. `Outfits / 10. List Outfits`
11. `Outfits / 11. Delete Outfit`
12. `Media / 12. Get Original Media`
13. `Media / 13. Get Processed Media`

Notes:

- `1. Obtain Google ID Token` is a reference entry only. Use it as the starting point for the OAuth helper in Postman, then paste the returned `id_token` into `googleIdToken`.
- `2. Google Login` stores `accessToken`, `refreshToken`, `userId`, and later requests reuse them automatically.
- For `Create Garment` and `Create Outfit`, select a file in Postman before sending.
- `Get Processed Media` only works if the media pipeline produced a processed file.
