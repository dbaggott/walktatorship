Build what this asks for.
If `docs/style-guide/STYLE_RULES.md` exists, follow it on every UI change.

You did this, but it isn't ready to land. Fix what is wrong with it:

The fast check, `mise exec -- ./gradlew assembleDebug testDebugUnitTest lintDebug`, failed with 1:

```
Picked up JAVA_TOOL_OPTIONS: -Djava.io.tmpdir=/Users/dan/git/walktatorship/.factory/local/cache/tmp -Duser.home=/Users/dan/git/walktatorship/.factory/local/cache/home
To honour the JVM settings for this build a single-use Daemon process will be forked. For more on this, please refer to https://docs.gradle.org/9.9.4/userguide/gradle_daemon.html#sec:disabling_the_daemon in the Gradle documentation.
Daemon will be stopped at the end of the build 
Reusing configuration cache.
> Task :app:generateDebugAssets UP-TO-DATE
> Task :app:preBuild UP-TO-DATE
> Task :app:preReleaseBuild UP-TO-DATE
> Task :app:preDebugUnitTestBuild UP-TO-DATE
> Task :app:preDebugBuild UP-TO-DATE
> Task :app:mergeDebugNativeDebugMetadata NO-SOURCE
> Task :app:javaPreCompileDebug UP-TO-DATE
> Task :app:createDebugCompatibleScreenManifests UP-TO-DATE
> Task :app:generateDebugGlobalSynthetics UP-TO-DATE
> Task :app:desugarDebugFileDependencies UP-TO-DATE
> Task :app:extractDeepLinksDebug UP-TO-DATE
> Task :app:validateSigningDebug UP-TO-DATE
> Task :app:writeDebugAppMetadata UP-TO-DATE
> Task :app:writeDebugSigningConfigVersions UP-TO-DATE
> Task :app:javaPreCompileDebugUnitTest UP-TO-DATE
> Task :app:preDebugAndroidTestBuild SKIPPED
> Task :app:mergeDebugJniLibFolders UP-TO-DATE
> Task :app:extractDeepLinksRelease UP-TO-DATE
> Task :app:extractProguardFiles UP-TO-DATE
> Task :app:generateDebugResources
> Task :app:mapDebugSourceSetPaths
> Task :app:checkDebugDuplicateClasses UP-TO-DATE
> Task :app:mergeDebugAssets UP-TO-DATE
> Task :app:checkDebugAarMetadata UP-TO-DATE
> Task :app:mergeLibDexDebug UP-TO-DATE
> Task :app:compressDebugAssets UP-TO-DATE
> Task :app:mergeDebugNativeLibs UP-TO-DATE
> Task :app:processDebugMainManifest UP-TO-DATE
> Task :app:processReleaseMainManifest UP-TO-DATE
> Task :app:stripDebugDebugSymbols UP-TO-DATE
> Task :app:processDebugManifest UP-TO-DATE
> Task :app:processDebugManifestForPackage UP-TO-DATE
> Task :app:processDebugNavigationResources
> Task :app:compileDebugNavigationResources UP-TO-DATE
> Task :app:packageDebugResources
> Task :app:mergeExtDexDebug UP-TO-DATE
> Task :app:mergeDebugUnitTestManifest UP-TO-DATE
> Task :app:processDebugUnitTestManifest UP-TO-DATE
> Task :app:parseDebugLocalResources
> Task :app:generateDebugRFile
> Task :app:mergeDebugResources
> Task :app:processDebugResources
> Task :app:packageDebugUnitTestForUnitTest

> Task :app:compileDebugKotlin FAILED
e: file:///Users/dan/git/walktatorship/.factory/local/checkouts/2/app/src/main/kotlin/app/dnbg/walktatorship/Laurel.kt:111:32 Argument type mismatch: actual type is 'Color?', but 'Color' was expected.
e: file:///Users/dan/git/walktatorship/.factory/local/checkouts/2/app/src/main/kotlin/app/dnbg/walktatorship/Laurel.kt:114:32 Null cannot be a value of a non-null type 'Color'.

[Incubating] Problems report is available at: file:///Users/dan/git/walktatorship/.factory/local/checkouts/2/build/reports/problems/problems-report.html

FAILURE: Build failed with an exception.

* What went wrong:
Execution failed for task ':app:compileDebugKotlin' (registered by plugin 'com.android.internal.application').
> A failure occurred while executing org.jetbrains.kotlin.compilerRunner.btapi.BuildToolsApiCompilationWork
   > Kotlin compiler: ARGUMENT_TYPE_MISMATCH
       Kotlin compiler error
         Argument type mismatch: actual type is 'Color?', but 'Color' was expected.
         Location: /Users/dan/git/walktatorship/.factory/local/checkouts/2/app/src/main/kotlin/app/dnbg/walktatorship/Laurel.kt:111

* Try:
> Run with --stacktrace option to get the stack trace.
> Run with --info or --debug option to get more log output.
> Run with --scan to get full insights from a Build Scan (powered by Develocity).
> Get more help at https://help.gradle.org.

BUILD FAILED in 9s
37 actionable tasks: 10 executed, 27 up-to-date
Configuration cache entry reused.
```

You are in a checkout of your own. Nobody is watching and nobody can answer, so decide for yourself, and don't ask.
If `changelog.d/README.md` exists, follow it on every change to the product.
Commit your work. Don't push: a script checks it and lands it after you.
If you can't sensibly go on without something only a person can give, commit nothing and say what you need.
People would rather see something than read about it. When it is about what they see, make a picture if you can, and put it in `.git/show`: what changed, or what you need them to decide, such as the choices beside each other. Show only what matters, at normal size rather than double, and no two that show the same. Name each file after what it shows. Never commit it.
End with two or three plain sentences for a person who doesn't read code: what they will notice, and anything you assumed that they might want otherwise. Leave out how it was done.
When something needs a person, say in a sentence or two why, and end with this JSON. A script lays it out for them. Leave it out when nothing does:
{"decisions": [{"name": "two to five words", "problem": "what goes wrong for them, in one to three sentences", "options": [{"what": "what would be done", "pros": "one short phrase", "cons": "one short phrase"}]}]}
Each thing to decide is one entry. Give at most three options that really differ, and the one you recommend first. Give none when there is nothing to choose, only something for them to do.
Every option has a real downside, also the one you recommend. If you can't name one, there is nothing to decide, so don't ask about it.
They don't read code: write what they would notice, without the names of files and functions, unless it is a file they have to touch.
To accept a problem as it is can be an option, if you say what could happen.
They answer by number and letter. `1A, 2B` is the first option of the first decision and the second of the second, as the factory's last question numbered them. `all recommended` is A everywhere. What they leave out isn't decided: say so, and don't choose for them. If nothing they chose needs a change, make none and begin your answer with "Go on".

---

What was asked for:

# Commonwealth: show what a pledge gives, and minutes you don't have, as pictures instead of sentences (#143)

I'm trying to get away from explanations. The Commonwealth card should show what a pledge gives, and how the hour stands when I'm short of minutes, as pictures instead of sentences.

## What a pledge gives

![Now and new, for five pledges, in light and dark](/Users/dan/git/walktatorship/.factory/local/runs/20261229-182840-build-feature-33270/pictures/62f396ff-5ecc-4f75-9634-2b84bb35e7b1.png)

- The dashed box shows only the reward. All its sentences go, also "A pledge of more than 24 hours gives rations."
- Rations are drawn as the black ration stamps they are, one for each. With more than 3, the number is beside them.
- For virtue, there are two pairs of leaves, the most that pledges can earn in a week. Green pairs are what this pledge would give, with "+1" or "+2" beside them. Pairs already earned that week are faded, with a tick. The others are outlines.
- A pledge that gives nothing shows no number, only outlines or ticked pairs.
- The box keeps the same height for every choice, so that nothing moves as the dials are turned.
- The question after the button shows the same picture in place of its sentence about the reward. Its other sentences stay.

## Minutes left in the hour

![Now and new, in five situations, in light and dark](/Users/dan/git/walktatorship/.factory/local/runs/20261229-182840-build-feature-33270/pictures/34122dd5-f9a6-4f08-9de9-24f43f6474ad.png)

- When my balance is less than this hour still allows, the part of the hour bar that I have no minutes for is gray. The large number is still what I can really use, with "this hour" below it.
- "That is all your minutes, fewer than this hour allows." and "You have no minutes left." go from the card.
- With a balance of 0, the card says "0 min left" and nothing below it, also when the hour's limit is used. Now it then says "Apps open at 3:00 PM", which is wrong, as apps stay blocked without minutes.
- With the hour's limit used and minutes in my balance, it says "40 min used" and "Apps open at 3:00 PM", as now.

## Also

- What stays: the opening sentence, "A pledge can't be taken back.", when the pledge ends, the rations it gives while it goes on, and the messages about a broken pledge and about blocking that isn't set up.
- A screen reader is still told all of it in words: what the pledge gives, and that the balance is less than the hour allows or is 0.
- It has to work with large text and on a narrow phone, where 7 stamps and their number must still fit.

## Turned down

- A row with the reward for every length, from 1 hour to 7 days: small, busy, and the same choice as the dial for the length.

The pictures use made-up numbers, and cards narrower than on a phone, so words come closer to the ring than they should. Where they and the words differ, the words count.
