Part C:

A. The design strategy used in the refactored solution included separating the type of action that is being carried out from how each of those actions is being carried out. The PaymentProcessor now only handles the how part of the problem by holding referenced objects, PaymentStrategy, and the work is delegated to one of the concrete strategies. 

B. This design was chosen because it simplifies code by removing the need for continuous if/else statements, making the program more readable. It is an improvement from the original code because it separates concerns, creates a flexible runtime, and preserves behavior for clearer error handling. 

Part D:

If Howard University were to add two more payment methods, Apple Pay and Google Pay, the new refactored implementation would have to add two more concrete strategy classes, ApplePayPayment.java and GooglePayPayment.java. Both of these strategies would then have to be registered in PaymentProcessor''s constructor, and then add unit testing for them in PaymentProcessorTest.java. None of the implementation would have to be heavily altered or edited, and the parts that do change are only added on to. 