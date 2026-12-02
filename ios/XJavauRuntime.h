#import <Foundation/Foundation.h>

NS_ASSUME_NONNULL_BEGIN

/// Starts an embedded, interpreter-only XJavau VM and invokes a Java main class.
/// The supplied classpath should point to JAR/class resources bundled in the app.
@interface XJavauRuntime : NSObject

/// Returns YES when the VM and the requested Java main class were started.
/// `mainClass` uses binary class notation, for example `com.example.Main`.
+ (BOOL)startMainClass:(NSString *)mainClass
             classpath:(NSString *)classpath
             arguments:(NSArray<NSString *> *)arguments
                 error:(NSError * _Nullable * _Nullable)error;

@end

NS_ASSUME_NONNULL_END
