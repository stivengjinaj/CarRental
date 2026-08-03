[![Review Assignment Due Date](https://classroom.github.com/assets/deadline-readme-button-22041afd0340ce965d47ae6ef1cefeee28c7c493a6346c4f15d667ab976d596c.svg)](https://classroom.github.com/a/XNd7JWFT)

Set of HTTP requests to validate the exposed endpoints in the file `Rent car service test.postman_collection.json`

API documentation for UserService on: http://localhost:8080/openapi/swagger-ui/index.html \
API documentation for ReservationService on: http://localhost:8081/openapi/swagger-ui/index.html \
API documentation for PaymentService on: http://localhost:8082/openapi/swagger-ui/index.html 

## IMPORTANT: 
- To see test coverage, go to the reports folder of each module
- To populate the databases with mock data, each microservice has a data.sql file with the queries.

## Payment Buyer Mock Account
- Email: buyerwebapp@personal.example.com
- Password: webapp2gruppo12

## KeyCloak Administration
- URL: http://localhost:9094
- Username: admin
- Password: password

## Frontend access
- http://localhost:8084/ui/
- http://localhost:8081/ui/

## Registration
Currently, we haven't fully implemented the registration 

## Users
### customers
username: lorenzo1 \
password: lorenzo \
\
username: stiven1 \
password: stiven \
\
username: john1 \
password: john \
\
username: jane1 \
password: jane \
### manager
username: admin \
password: admin 

### fleet manager
username: fleet_manager1 \
password: fleet_manager 

### staff
username: staff1 \
password: staff 

### KeyCloak command to fully export
> docker exec -it keycloak /opt/keycloak/bin/kc.sh export --dir /opt/keycloak/data/import --realm car-rental


## Backend payment schema (***NEEDS MERMAID PLUGIN***)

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