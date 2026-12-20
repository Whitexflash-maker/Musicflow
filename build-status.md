# Build result

- commit: 2a67ab49cb26fcba9d9c5944cf6de1770577f91c
- result: failure
- run: https://github.com/Whitexflash-maker/Musicflow/actions/runs/50690756165

```
e: The daemon has terminated unexpectedly on startup attempt #1 with error code: 0. The daemon process output:
    1. Kotlin compile daemon is ready
e: file:///home/runner/work/Musicflow/Musicflow/app/src/main/java/com/musicflow/app/feature/home/HomeScreen.kt:55:27 Unresolved reference 'HomeViewModel'.
e: file:///home/runner/work/Musicflow/Musicflow/app/src/main/java/com/musicflow/app/feature/home/HomeScreen.kt:55:43 Cannot infer type for this parameter. Please specify it explicitly.
e: file:///home/runner/work/Musicflow/Musicflow/app/src/main/java/com/musicflow/app/feature/home/HomeScreen.kt:60:56 Unresolved reference 'load'.
e: file:///home/runner/work/Musicflow/Musicflow/app/src/main/java/com/musicflow/app/feature/home/HomeScreen.kt:63:18 Cannot infer type for this parameter. Please specify it explicitly.
e: file:///home/runner/work/Musicflow/Musicflow/app/src/main/java/com/musicflow/app/feature/home/HomeScreen.kt:63:18 Property delegate must have a 'getValue(Nothing?, KProperty0<ERROR CLASS: Cannot infer argument for type parameter T>)' method. None of the following functions is applicable:
fun <T> State<T>.getValue(thisObj: Any?, property: KProperty<*>): T
e: file:///home/runner/work/Musicflow/Musicflow/app/src/main/java/com/musicflow/app/feature/home/HomeScreen.kt:63:28 Unresolved reference 'songs'.
e: file:///home/runner/work/Musicflow/Musicflow/app/src/main/java/com/musicflow/app/feature/home/HomeScreen.kt:63:34 Cannot infer type for this parameter. Please specify it explicitly.
e: file:///home/runner/work/Musicflow/Musicflow/app/src/main/java/com/musicflow/app/feature/home/HomeScreen.kt:64:27 Cannot infer type for this parameter. Please specify it explicitly.
e: file:///home/runner/work/Musicflow/Musicflow/app/src/main/java/com/musicflow/app/feature/home/HomeScreen.kt:64:27 Property delegate must have a 'getValue(Nothing?, KProperty0<ERROR CLASS: Cannot infer argument for type parameter T>)' method. None of the following functions is applicable:
fun <T> State<T>.getValue(thisObj: Any?, property: KProperty<*>): T
e: file:///home/runner/work/Musicflow/Musicflow/app/src/main/java/com/musicflow/app/feature/home/HomeScreen.kt:64:37 Unresolved reference 'currentMediaId'.
e: file:///home/runner/work/Musicflow/Musicflow/app/src/main/java/com/musicflow/app/feature/home/HomeScreen.kt:64:52 Cannot infer type for this parameter. Please specify it explicitly.
e: file:///home/runner/work/Musicflow/Musicflow/app/src/main/java/com/musicflow/app/feature/home/HomeScreen.kt:66:15 Overload resolution ambiguity between candidates:
fun <T> Array<out T>.isEmpty(): Boolean
fun BooleanArray.isEmpty(): Boolean
fun ByteArray.isEmpty(): Boolean
fun CharArray.isEmpty(): Boolean
fun DoubleArray.isEmpty(): Boolean
fun FloatArray.isEmpty(): Boolean
--
e: file:///home/runner/work/Musicflow/Musicflow/app/src/main/java/com/musicflow/app/feature/home/HomeScreen.kt:71:25 Cannot infer type for this parameter. Please specify it explicitly.
e: file:///home/runner/work/Musicflow/Musicflow/app/src/main/java/com/musicflow/app/feature/home/HomeScreen.kt:71:41 Cannot infer type for this parameter. Please specify it explicitly.
e: file:///home/runner/work/Musicflow/Musicflow/app/src/main/java/com/musicflow/app/feature/home/HomeScreen.kt:71:49 Overload resolution ambiguity between candidates:
fun <T, R : Comparable<R>> Array<out T>.sortedByDescending(crossinline selector: (T) -> R?): List<T>
fun <R : Comparable<R>> BooleanArray.sortedByDescending(crossinline selector: (Boolean) -> R?): List<Boolean>
fun <R : Comparable<R>> ByteArray.sortedByDescending(crossinline selector: (Byte) -> R?): List<Byte>
fun <R : Comparable<R>> CharArray.sortedByDescending(crossinline selector: (Char) -> R?): List<Char>
fun <R : Comparable<R>> DoubleArray.sortedByDescending(crossinline selector: (Double) -> R?): List<Double>
fun <R : Comparable<R>> FloatArray.sortedByDescending(crossinline selector: (Float) -> R?): List<Float>
--
e: file:///home/runner/work/Musicflow/Musicflow/app/src/main/java/com/musicflow/app/feature/home/HomeScreen.kt:71:68 Unresolved reference 'dateAddedSec'.
e: file:///home/runner/work/Musicflow/Musicflow/app/src/main/java/com/musicflow/app/feature/home/HomeScreen.kt:71:70 Unresolved reference 'it'.
e: file:///home/runner/work/Musicflow/Musicflow/app/src/main/java/com/musicflow/app/feature/home/HomeScreen.kt:71:88 Overload resolution ambiguity between candidates:
fun <T> Array<out T>.take(n: Int): List<T>
fun BooleanArray.take(n: Int): List<Boolean>
fun ByteArray.take(n: Int): List<Byte>
fun CharArray.take(n: Int): List<Char>
fun DoubleArray.take(n: Int): List<Double>
fun FloatArray.take(n: Int): List<Float>
--
e: file:///home/runner/work/Musicflow/Musicflow/app/src/main/java/com/musicflow/app/feature/home/HomeScreen.kt:72:22 Cannot infer type for this parameter. Please specify it explicitly.
e: file:///home/runner/work/Musicflow/Musicflow/app/src/main/java/com/musicflow/app/feature/home/HomeScreen.kt:72:38 Cannot infer type for this parameter. Please specify it explicitly.
e: file:///home/runner/work/Musicflow/Musicflow/app/src/main/java/com/musicflow/app/feature/home/HomeScreen.kt:72:46 Overload resolution ambiguity between candidates:
fun <T> Iterable<T>.shuffled(): List<T>
fun <T> Sequence<T>.shuffled(): Sequence<T>
e: file:///home/runner/work/Musicflow/Musicflow/app/src/main/java/com/musicflow/app/feature/home/HomeScreen.kt:72:57 Overload resolution ambiguity between candidates:
fun <T> Array<out T>.take(n: Int): List<T>
fun BooleanArray.take(n: Int): List<Boolean>
fun ByteArray.take(n: Int): List<Byte>
fun CharArray.take(n: Int): List<Char>
fun DoubleArray.take(n: Int): List<Double>
fun FloatArray.take(n: Int): List<Float>
--
e: file:///home/runner/work/Musicflow/Musicflow/app/src/main/java/com/musicflow/app/feature/home/HomeScreen.kt:94:32 Argument type mismatch: actual type is 'kotlin.Char', but 'com.musicflow.app.domain.model.Song' was expected.
e: file:///home/runner/work/Musicflow/Musicflow/app/src/main/java/com/musicflow/app/feature/home/HomeScreen.kt:95:42 Unresolved reference 'id'.
e: file:///home/runner/work/Musicflow/Musicflow/app/src/main/java/com/musicflow/app/feature/home/HomeScreen.kt:96:47 Unresolved reference 'play'.
e: file:///home/runner/work/Musicflow/Musicflow/app/src/main/java/com/musicflow/app/feature/home/HomeScreen.kt:100:26 Unresolved reference 'size'.
e: file:///home/runner/work/Musicflow/Musicflow/app/src/main/java/com/musicflow/app/feature/home/HomeScreen.kt:110:53 Cannot infer type for this parameter. Please specify it explicitly.
e: file:///home/runner/work/Musicflow/Musicflow/app/src/main/java/com/musicflow/app/feature/home/HomeScreen.kt:110:56 Cannot infer type for this parameter. Please specify it explicitly.
e: file:///home/runner/work/Musicflow/Musicflow/app/src/main/java/com/musicflow/app/feature/home/HomeScreen.kt:110:69 Unresolved reference 'id'.
e: file:///home/runner/work/Musicflow/Musicflow/app/src/main/java/com/musicflow/app/feature/home/HomeScreen.kt:110:77 Cannot infer type for this parameter. Please specify it explicitly.
e: file:///home/runner/work/Musicflow/Musicflow/app/src/main/java/com/musicflow/app/feature/home/HomeScreen.kt:110:84 Cannot infer type for this parameter. Please specify it explicitly.
e: file:///home/runner/work/Musicflow/Musicflow/app/src/main/java/com/musicflow/app/feature/home/HomeScreen.kt:111:21 @Composable invocations can only happen from the context of a @Composable function
e: file:///home/runner/work/Musicflow/Musicflow/app/src/main/java/com/musicflow/app/feature/home/HomeScreen.kt:113:42 Unresolved reference 'id'.
e: file:///home/runner/work/Musicflow/Musicflow/app/src/main/java/com/musicflow/app/feature/home/HomeScreen.kt:114:47 Unresolved reference 'play'.
e: file:///home/runner/work/Musicflow/Musicflow/app/src/main/java/com/musicflow/app/feature/home/HomeScreen.kt:122:33 Unresolved reference 'size'.

> Task :app:compileDebugKotlin FAILED
gradle/actions: Writing build results to /home/runner/work/_temp/.gradle-actions/build-results/__run_2-1797807352669.json

FAILURE: Build failed with an exception.

* What went wrong:
Execution failed for task ':app:compileDebugKotlin'.
> A failure occurred while executing org.jetbrains.kotlin.compilerRunner.GradleCompilerRunnerWithWorkers$GradleKotlinCompilerWorkAction
   > Compilation error. See log for more details

* Try:
> Run with --info or --debug option to get more log output.
> Run with --scan to get full insights.
--
org.gradle.api.tasks.TaskExecutionException: Execution failed for task ':app:compileDebugKotlin'.
	at org.gradle.api.internal.tasks.execution.ExecuteActionsTaskExecuter.lambda$executeIfValid$1(ExecuteActionsTaskExecuter.java:130)
	at org.gradle.internal.Try$Failure.ifSuccessfulOrElse(Try.java:293)
	at org.gradle.api.internal.tasks.execution.ExecuteActionsTaskExecuter.executeIfValid(ExecuteActionsTaskExecuter.java:128)
	at org.gradle.api.internal.tasks.execution.ExecuteActionsTaskExecuter.execute(ExecuteActionsTaskExecuter.java:116)
	at org.gradle.api.internal.tasks.execution.FinalizePropertiesTaskExecuter.execute(FinalizePropertiesTaskExecuter.java:46)
	at org.gradle.api.internal.tasks.execution.ResolveTaskExecutionModeExecuter.execute(ResolveTaskExecutionModeExecuter.java:51)
--
BUILD FAILED in 20s
30 actionable tasks: 13 executed, 17 from cache
```
