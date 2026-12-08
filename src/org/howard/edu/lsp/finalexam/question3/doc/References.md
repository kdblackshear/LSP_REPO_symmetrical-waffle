Conversation with Gemini

ME: Can you help me with this implementation, provided thoughtful explanations for my understanding?: [Question 3 Background and Given Code]

GEMINI: Here is a structured object-oriented design evaluation of ReservationProcessor.java for Part A, along with explanations of why each issue weakens maintainability and extensibility as Howard University expands the system.

1. Violation of the Single Responsibility Principle (SRP)
In ReservationProcessor, both the class and processReservation() bundle multiple distinct responsibilities into a single place:

Pricing & discount calculation: Determining hourlyRate based on facilityType and applying discount multipliers (0.50 for "STUDENT", 0.75 for "FACULTY") to compute total.

Record persistence: Opening new FileWriter("reservations.txt", true) and appending comma-separated fields (requesterName, facilityName, hours, total).

Confirmation output & notification: Printing confirmation lines via System.out.println(...) and logging "Sending confirmation to " + requesterEmail along with LocalDateTime.now().

Why this is poor OO design: Because multiple actors and reasons to change converge in one method, changes to how records are stored (for example, moving from reservations.txt to a database) or how notifications are sent require modifying the same class that handles reservation pricing and workflow. Cohesive classes should each have a single, well-defined responsibility.

2. Violation of the Open/Closed Principle (OCP) via Conditional Logic
processReservation() relies on hardcoded if-else branches checking string values for both facilityType ("CLASSROOM", "CONFERENCE_ROOM", "AUDITORIUM") and requesterType ("STUDENT", "FACULTY").

Why this is poor OO design: A class should be open for extension, but closed for modification. Whenever the university introduces a new facility type (such as a lab or studio) or a new requester category or pricing rule, a developer must open processReservation() and alter its conditional logic. Polymorphism or strategy/policy abstractions allow new facility or requester behaviors to be added without editing existing, tested code.

3. Lack of Encapsulation (Exposed public Fields)
All six attributes of ReservationProcessor—requesterName, requesterEmail, facilityName, facilityType, requesterType, and hours—are declared public.

Why this is poor OO design: Encapsulation hides internal representation and protects object invariants. Making these fields public exposes raw state directly to external callers, allowing any part of the program to overwrite fields arbitrarily without going through controlled operations or protecting consistent state transitions.

4. Primitive Obsession and Missing Domain Abstractions
Rather than modeling core domain concepts as distinct types, ReservationProcessor represents key concepts using primitive and built-in types (String, int, double) inside one procedural block:

Facility categories and base rates are encoded as raw strings and literal numbers (50.0, 100.0, 250.0) inside if-else checks.

Requester roles and discount rules are encoded as raw strings ("STUDENT", "FACULTY") and literal multipliers (0.50, 0.75).

A reservation itself, its pricing calculation, its stored record, and its confirmation notification are not modeled as separate domain objects or abstractions.

Why this is poor OO design: Primitive obsession pushes domain rules into scattered conditionals instead of placing behavior where the data belongs. Modeling facilities, requesters/pricing policies, records, and notifications as cohesive abstractions makes the design clearer and easier to evolve.

5. Tight Coupling to Concrete I/O Mechanisms
Inside processReservation(), the business workflow directly instantiates new FileWriter("reservations.txt", true) and writes directly to standard output via System.out.println.

Why this is poor OO design: High-level reservation processing logic is tightly coupled to low-level, concrete mechanisms (a specific file path "reservations.txt" and console output). Depending on abstractions (such as a repository interface for saving records and a notification interface for sending confirmations) decouples domain logic from infrastructure details and supports swapping implementations cleanly.

Summary Table for Quick Review
OO Principle / Heuristic	Evidence in ReservationProcessor.java	Design Impact
Single Responsibility Principle	Pricing, file writing (FileWriter), and console/email confirmation messages all live in processReservation()	Multiple reasons to change; unrelated changes risk breaking core logic
Open/Closed Principle	if-else chains on facilityType and requesterType strings	Adding new facility or requester types requires modifying existing code
Encapsulation	public fields (requesterName, requesterEmail, facilityName, facilityType, requesterType, hours)	External code can directly access and alter state without boundary control
Domain Modeling / Low Primitive Obsession	Raw String types and literal rates/discounts (50.0, 0.50, etc.) in procedural checks	Domain rules are scattered rather than encapsulated in cohesive types
Loose Coupling to Abstractions	Direct new FileWriter("reservations.txt", true) and System.out.println calls	Hardwired to file and console I/O rather than swappable abstractions
If you have Part B or additional questions from this prompt, feel free to share them and we can work through them next.

ME: How can this code be improved, using CRC cards?

GEMINI: A CRC (Class-Responsibility-Collaborator) model separates ReservationProcessor into cohesive domain classes where each class owns one responsibility and collaborates through clean abstractions.

1. CRC Cards for the Redesigned System
Core Domain Models
Class: Reservation	
Responsibilities	Collaborators
• Store encapsulated reservation data (requester, facility, duration, timestamp, confirmation status)


• Coordinate calculation of total reservation cost


• Provide formatted summary details for receipts or persistence

Requester


Facility


PricingPolicy

Class: Facility (Abstract Class or Interface)	
Responsibilities	Collaborators
• Encapsulate facility identity (name, capacity/location metadata)


• Define base hourly rental rate


• Subclasses (Classroom, ConferenceRoom, Auditorium) supply their own specific rates

Reservation
Class: Requester (Abstract Class or Interface)	
Responsibilities	Collaborators
• Encapsulate requester contact information (name, email)


• Identify requester role or associate with a discount tier


• Subclasses (StudentRequester, FacultyRequester, ExternalRequester) or role strategies define eligibility

Reservation


PricingPolicy

Pricing & Policy Abstraction
Class: PricingPolicy (Interface / Strategy)	
Responsibilities	Collaborators
• Calculate final reservation cost using the facility's base rate, duration, and requester discount rules


• Allow new discount tiers (e.g., alumni, staff, holiday rates) to be added without changing Reservation

Facility


Requester

Infrastructure & Workflow Abstractions
Class: ReservationRepository (Interface)	
Responsibilities	Collaborators
• Persist and retrieve reservation records


• Concrete implementation (FileReservationRepository, later DatabaseReservationRepository) handles storage format

Reservation
Class: NotificationService (Interface)	
Responsibilities	Collaborators
• Deliver reservation confirmation messages to the requester


• Concrete implementation (EmailNotificationService, ConsoleNotificationService) formats and sends alerts

Reservation


Requester

Class: ReservationService (Coordinator)	
Responsibilities	Collaborators
• Orchestrate the end-to-end reservation workflow (validate request, compute cost, save record, send confirmation)


• Depend on interfaces rather than concrete I/O classes

Reservation


PricingPolicy


ReservationRepository


NotificationService

2. How This CRC Design Solves Each Deficiencies from Part A
Restores Single Responsibility:

Facility and PricingPolicy own pricing rules.

ReservationRepository owns persistence.

NotificationService owns sending confirmations.

ReservationService solely coordinates the high-level workflow.

Satisfies the Open/Closed Principle:

Adding a new facility (e.g., Laboratory) only requires adding a new Facility subclass—no if-else edits.

Adding a new discount rule only requires a new PricingPolicy or Requester subtype.

Enforces Encapsulation:

Raw public fields are replaced with private attributes inside Reservation, Facility, and Requester, exposed only through constructors and controlled behavior.

Eliminates Primitive Obsession:

Raw strings ("CLASSROOM", "STUDENT") become first-class domain objects (Facility, Requester) that carry their own state and behavior.

Decouples Business Logic from I/O:

ReservationService collaborates with the ReservationRepository and NotificationService interfaces, allowing Howard University to swap reservations.txt for a SQL database or console prints for real SMTP emails without touching core reservation logic.

3. Example Collaborating Structure in Java
Java
// Domain Abstractions
public abstract class Facility {
    private final String name;
    protected Facility(String name) { this.name = name; }
    public String getName() { return name; }
    public abstract double getHourlyRate();
}

public class Classroom extends Facility {
    public Classroom(String name) { super(name); }
    @Override public double getHourlyRate() { return 50.0; }
}

public abstract class Requester {
    private final String name;
    private final String email;
    protected Requester(String name, String email) {
        this.name = name;
        this.email = email;
    }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public abstract double getDiscountMultiplier();
}

public class StudentRequester extends Requester {
    public StudentRequester(String name, String email) { super(name, email); }
    @Override public double getDiscountMultiplier() { return 0.50; }
}

// Infrastructure Interfaces
public interface ReservationRepository {
    void save(Reservation reservation);
}

public interface NotificationService {
    void sendConfirmation(Reservation reservation);
}

// Workflow Coordinator
public class ReservationService {
    private final ReservationRepository repository;
    private final NotificationService notifier;

    public ReservationService(ReservationRepository repository, NotificationService notifier) {
        this.repository = repository;
        this.notifier = notifier;
    }

    public void process(Reservation reservation) {
        repository.save(reservation);
        notifier.sendConfirmation(reservation);
    }
}