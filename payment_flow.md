# Flusso di comunicazione

````mermaid 
sequenceDiagram
    participant FE as Frontend
    participant RS as ReservationService
    participant US as UserService
    participant PS as PaymentService
    participant PP as PaypalService
    participant DBZ as Debezium
    participant KF as Kafka

%% Reservation creation
    FE ->> RS: Reservation()
    activate RS
    RS ->> US: CheckUser()
    US -->> RS: UserOK()
    RS ->> RS: CheckAvailability()
    RS ->> RS: Mark reservation as CREATED
    RS -->> FE: ReservationOK()
    deactivate RS

%% Request payment
    FE ->> RS: RequestPayment()
    activate RS
    RS ->> PS: RequestPayment()
    activate PS
    PS ->> PS: Mark payment as CREATED
    PS ->> PP: CreatePayment()
    PP -->> PS: PaymentURL
    PS ->> PS: Mark payment as PENDING
    PS -->> RS: PaymentURL
    deactivate PS
    RS -->> FE: PaymentURL
    deactivate RS

%% User redirected to PayPal
    FE ->> PP: Redirect to PayPal

%% PayPal payment completed by user
    PP -->> PS: PaymentCallback(success)
    activate PS
    PS -->> FE: Order Summary
    PS ->> PS: Insert PaymentCompleted event into outbox table
    DBZ ->> PS: Listens to the outbox table
    activate DBZ
    PS -->> DBZ: Capture new event
    deactivate PS
    DBZ -->> KF: Publish PaymentCompleted event
    deactivate DBZ

%% Kafka notifies PaymentService to process it
    KF -->> PS: Process PaymentCompleted event
    activate PS
    PS ->> PP: VerifyPaymentStatus()
    PP -->> PS: Status = COMPLETED
    PS ->> PS: Mark payment as COMPLETED
    PS ->> RS: PymentCompleted()
    RS ->> RS: Mark reservation as COMPLETED
    RS -->> PS: ReservationOK()
    PS ->> PP: Acknowledge callback
    PS -->> KF: Acknowledge event
    deactivate PS
````