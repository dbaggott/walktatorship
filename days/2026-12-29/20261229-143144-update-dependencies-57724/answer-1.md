I moved the app's build from Java 25 to Java 27 and committed it; everything else was already on its newest stable version.

The full checks passed on Java 27, with all 257 tests passing and none skipped. A release-style build signed with a throwaway key also worked, as did the release script tests. I changed the Java version in the automated check and release setups to match.

You should notice nothing different in the app. I assumed you want the newest Java even though it isn't a long-term support version: it stops getting fixes when Java 28 comes out, so it will need moving again then. If you'd rather stay on long-term support versions, Java 25 is the current one.