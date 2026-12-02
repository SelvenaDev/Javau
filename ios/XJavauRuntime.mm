#import "XJavauRuntime.h"

#include <jni.h>

static NSString * const XJavauErrorDomain = @"dev.selvena.javau.xjavau";

@implementation XJavauRuntime

+ (BOOL)startMainClass:(NSString *)mainClass
             classpath:(NSString *)classpath
             arguments:(NSArray<NSString *> *)arguments
                 error:(NSError **)error {
    if (mainClass.length == 0 || classpath.length == 0) {
        if (error) *error = [NSError errorWithDomain:XJavauErrorDomain
                                                code:1
                                            userInfo:@{NSLocalizedDescriptionKey: @"mainClass and classpath are required"}];
        return NO;
    }

    // XJavau is deliberately interpreter-only on iOS. The VM must be linked
    // statically into the app; no dlopen or runtime code generation is used.
    const char *options[] = {
        "-Xjavau",
        [[NSString stringWithFormat:@"-Djava.class.path=%@", classpath] UTF8String]
    };
    JavaVMOption vmOptions[2];
    for (int i = 0; i < 2; ++i) {
        vmOptions[i].optionString = const_cast<char *>(options[i]);
        vmOptions[i].extraInfo = nullptr;
    }

    JavaVMInitArgs vmArgs;
    vmArgs.version = JNI_VERSION_1_8;
    vmArgs.nOptions = 2;
    vmArgs.options = vmOptions;
    vmArgs.ignoreUnrecognized = JNI_FALSE;

    JavaVM *vm = nullptr;
    JNIEnv *env = nullptr;
    jint result = JNI_CreateJavaVM(&vm, reinterpret_cast<void **>(&env), &vmArgs);
    if (result != JNI_OK || env == nullptr) {
        if (error) *error = [NSError errorWithDomain:XJavauErrorDomain
                                                code:2
                                            userInfo:@{NSLocalizedDescriptionKey:
                                                           [NSString stringWithFormat:@"JNI_CreateJavaVM failed (%d)", result]}];
        return NO;
    }

    jclass klass = env->FindClass(mainClass.UTF8String);
    if (klass == nullptr) {
        if (error) *error = [NSError errorWithDomain:XJavauErrorDomain
                                                code:3
                                            userInfo:@{NSLocalizedDescriptionKey: @"Java main class was not found"}];
        return NO;
    }

    jmethodID mainMethod = env->GetStaticMethodID(klass, "main", "([Ljava/lang/String;)V");
    if (mainMethod == nullptr) {
        if (error) *error = [NSError errorWithDomain:XJavauErrorDomain
                                                code:4
                                            userInfo:@{NSLocalizedDescriptionKey: @"Java main(String[]) was not found"}];
        return NO;
    }

    jclass stringClass = env->FindClass("java/lang/String");
    jobjectArray javaArgs = env->NewObjectArray((jsize)arguments.count, stringClass, nullptr);
    for (NSUInteger i = 0; i < arguments.count; ++i) {
        jstring value = env->NewStringUTF(arguments[i].UTF8String);
        env->SetObjectArrayElement(javaArgs, (jsize)i, value);
        env->DeleteLocalRef(value);
    }

    env->CallStaticVoidMethod(klass, mainMethod, javaArgs);
    if (env->ExceptionCheck()) {
        env->ExceptionDescribe();
        if (error) *error = [NSError errorWithDomain:XJavauErrorDomain
                                                code:5
                                            userInfo:@{NSLocalizedDescriptionKey: @"Java main() raised an exception"}];
        return NO;
    }
    return YES;
}

@end
