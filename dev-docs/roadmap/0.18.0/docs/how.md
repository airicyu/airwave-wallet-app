# 0.18.0 how

Direction only. The INDEX is the requirement.

## Track 1

1. Add a pure function next to the activity mapper. It takes the rows already shown, the latest cursor, and one page result. A first-page failure returns the error phase and no rows. A later-page failure returns the same rows, the same cursor, `hasMore` still true, and the older-page error. A successful page appends mapped rows whose signature is new. `hasMore` is true only when the raw array length is 20 and at least one row was appended. The next cursor is the signature of the last array element that has a non-empty signature.
2. Unit tests cover the five cases named in the INDEX. They do not call the network.

## Track 2

3. `ActivityModel` is the only caller of that function. The list composable does not merge rows. The first load still has no `before`. A later load sends the cursor. Leaving the Activity tab and coming back, or changing the active account, cluster, RPC URL, or Helius field, drops the list and loads a first page with no `before`. A stale generation does not write.
4. The list sentinel requests the next page only while it is inside the visible `LazyColumn`, nothing is in flight, and `hasMore` is true. After an older-page error, that request waits until the sentinel has left the visible list and entered it again.
5. Check with the Gradle command in the INDEX, then walk acceptance items 1–4 on an emulator. Capture the first page, the list after older rows append, and the older-page error line.
