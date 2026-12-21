# Build result

- commit: a48f2b74eb934e51dea7d0e7ee786d2d5255c86d
- result: success
- run: https://github.com/Whitexflash-maker/Musicflow/actions/runs/50742235785

```
> Task :app:compressDebugAssets FROM-CACHE
> Task :app:desugarDebugFileDependencies FROM-CACHE
> Task :app:dexBuilderDebug FROM-CACHE
> Task :app:mergeDebugGlobalSynthetics FROM-CACHE
> Task :app:mergeDebugJniLibFolders
> Task :app:checkDebugDuplicateClasses
> Task :app:mergeDebugNativeLibs
> Task :app:mergeExtDexDebug FROM-CACHE
> Task :app:mergeLibDexDebug FROM-CACHE
> Task :app:mergeProjectDexDebug FROM-CACHE

> Task :app:stripDebugDebugSymbols
Unable to strip the following libraries, packaging them as they are: libandroidx.graphics.path.so.

> Task :app:mergeDebugJavaResource
> Task :app:validateSigningDebug
> Task :app:writeDebugAppMetadata
> Task :app:writeDebugSigningConfigVersions
> Task :app:packageDebug
> Task :app:createDebugApkListingFileRedirect
> Task :app:assembleDebug
gradle/actions: Writing build results to /home/runner/work/_temp/.gradle-actions/build-results/__run_2-1797834120864.json

BUILD SUCCESSFUL in 18s
49 actionable tasks: 19 executed, 30 from cache
```
