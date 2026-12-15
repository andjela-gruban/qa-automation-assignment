# Test scenarios

`[x]` = tested, `[ ]` = not tested yet
(A) = automated, (M) = tested manually only

## API - positive flow
- [x] (A) Create user -> 201
- [x] (A) Generate token -> 200
- [x] (A) Verify the user is authorized -> 200, body true
- [x] (A) Get book list -> 200
- [x] (A) Add book to collection -> 201
- [x] (A) Verify book was added -> 200
- [x] (A) Replace book with another -> 200
- [x] (A) Remove book -> 204
- [x] (A) Verify book was removed -> 200, books empty
- [x] (A) Cleanup: delete user -> 204

## API - negative
- [x] (M) Weak password ("test") -> 400, code 1300, user is not created
- [x] (M) Empty userName -> 400, code 1200, "UserName and Password required"
- [x] (M) Create the same user twice -> 406, code 1204, "User exists!"
- [x] (A) Wrong credentials for token -> 200, status "Failed", token null
- [x] (M) Non-existing username for token -> 200, status "Failed", "User authorization failed.", token null
- [x] (M) Authorization with non-existing username -> 404, code 1207, "User not found!"
- [x] (M) Old token after generating a new one -> 401, code 1200
- [x] (M) Get user with wrong ID -> 401, code 1207, "User not found!"
- [x] (A) Get another user's data with own token -> 401, code 1200
- [x] (A) Add book to another user's collection -> 401, code 1200, collection stays empty
- [x] (M) Delete user with wrong token -> 401, code 1200
- [x] (M) Delete user with wrong ID -> 200, code 1207, "User Id not correct!"
- [ ] Delete user with wrong ID and wrong token -> 401
- [x] (M) Wrong API URL -> 200, HTML page instead of 404
- [x] (M) Add book without token -> 401, code 1200
- [x] (M) Add book with non-existing ISBN -> 400, code 1205
- [x] (M) Add the same book twice -> 400, code 1210
- [x] (M) Replace a book not in the collection -> 400, code 1206

## API - username (check actual behavior)
- [ ] Only spaces
- [x] (M) Only numbers: single digit -> accepted
- [x] (M) Only special characters: "*" -> accepted

## UI - Web Tables
- [x] (A) Add a valid record, every column has the entered value
- [x] (A) Invalid email is rejected, record is not added
- [x] (A) Invalid age is rejected
- [x] (A) Invalid salary is rejected
- [x] (A) Empty first name is rejected
- [x] (A) Edit a record with an invalid email, old value stays
- [x] (A) Close the form without saving, record is not added
- [ ] Search for a non-existing name

## UI - Upload & Download
- [x] (A) Upload a file, page shows the file name
- [x] (A) Download a file, content matches the file offered by the page
- [ ] No file selected: not applicable, the page has no submit button or validation

## Findings (manual testing in Postman)
- API accepts "*" or a single digit as username (no length or
  character validation) -> expected 400, actual 201
- GenerateToken returns 200 for wrong password or non-existing username
  -> 401 would be expected
- DELETE user with wrong ID returns 200 with error code 1207
  -> 4xx would be expected
- Same wrong ID gives different responses: GET 401
  "User not found!", DELETE 200 "User Id not correct!"
- Non-existing username gives different responses: GenerateToken 200
  "User authorization failed.", Authorized 404 "User not found!"
- Unknown API URL returns 200 with HTML page
  -> 404 would be expected
- The JWT token returned by GenerateToken contains the username and the
  plain-text password in its payload (JWT is only signed, not encrypted)
