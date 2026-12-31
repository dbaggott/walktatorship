The change does what was asked, and I found no way it could cause harm.

- **What changed:** it renames the state variable, the function parameters and the string resource (`explain_virtue` is now `open_virtue`), and rewords the matching comments. The spoken action label is still "show what earned it", and the logic is unchanged.
- **Nothing left behind:** I searched the repository, excluding build and tool folders, and found no remaining reference to the old names. The only other "explained" string, `rest_explained`, belongs to the rest feature and has nothing to do with the virtue box.
- **Not run:** I didn't build the app or run its tests. This verdict comes from reading the diff and searching the code.

{"problems": []}