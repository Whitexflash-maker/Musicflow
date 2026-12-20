# Build result

- commit: d9b01de44671777ec4cbb46f91300b4b09bca711
- result: success
- run: https://github.com/Whitexflash-maker/Musicflow/actions/runs/50686520757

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
gradle/actions: Writing build results to /home/runner/work/_temp/.gradle-actions/build-results/__run_2-1797804540527.json

BUILD SUCCESSFUL in 21s
49 actionable tasks: 19 executed, 30 from cache
```
