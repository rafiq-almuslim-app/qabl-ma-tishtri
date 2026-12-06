# Signing key

The keystore for `com.moazy.qablamma` (alias `app`) is NOT in this public repo.
It lives in the private repo `rafiq-almuslim-app/qabl-ma-tishtri-key` as `ks.jks`,
next to a NOTES.md with the alias and passwords.

Every future build must be signed with that key. A build signed with any other key
cannot install over an existing copy, so the user would have to uninstall first and
would lose his saved budget and favourites.
