1. 
Class: Reservation

Responsibilities: 
- Store encapsulated reservation data (requester, facility, duration, timestamp, confirmation status)
- Coordinate calculation of total reservation cost
- Provide formatted summary details for receipts or persistence

Collaborators: Requester, Facility, PricingPoicy

2. 
Class: Facility

Responsibilities: 
- Encapsulate facility identity (name, capacity/location metadata)
- Define base hourly rental rate
- Subclasses (Classroom, ConferenceRoom, Auditorium) supply their own specific rates

Collaborators: Reservation

3. 
Class: Requester

Responsibilities: 
- Encapsulate requester contact information (name, email)
- Identify requester role or associate with a discount tier
- Subclasses (StudentRequester, FacultyRequester, ExternalRequester) or role strategies define eligibility

Collaborators: Reservation, PricingPolicy

4. 
Class: PricingPolicy

Responsibilities: 
- Calculate final reservation cost using the facility's base rate, duration, and requester discount rules
- Allow new discount tiers (e.g., alumni, staff, holiday rates) to be added without changing Reservation

Collaborators: Facility, Requester

5. 
Class: ReservationsRepository

Responsibilities: 
- Persist and retrieve reservation records
- Concrete implementation (FileReservationRepository, later DatabaseReservationRepository) handles storage format

Collaborators: Reservation

6. 
Class: NotificationService

Responsibilities: 
- Deliver reservation confirmation messages to the requester
- Concrete implementation (EmailNotificationService, ConsoleNotificationService) formats and sends alerts

Collaborators: Reservation, Requester

7.
Class: ReservationService

Responsibilities:
- Orchestrate the end-to-end reservation workflow (validate request, compute cost, save record, send confirmation)
- Depend on interfaces rather than concrete I/O classes

Collaborators: Reservation, PricingPolicy, ReservationRepository, NotificationService