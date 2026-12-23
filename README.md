# railway-management-system
# Railway Management System

A Java console-based railway management system that uses file handling to search trains, view fares, book tickets and retrieve bookings by ticket ID. Built as a Class 12 school project.

## Features
- Search trains between two stations
- View departure time, arrival time, and AC and Non-AC fares
- Book tickets for up to 6 passengers
- Generate a unique ticket ID for each booking
- Retrieve a booking using its ticket ID
- View railway helpline information

## Concepts Used
- Classes and objects
- File handling (`BufferedReader`, `FileWriter`, `PrintWriter`)
- Collections (`ArrayList`, `HashSet`)
- Exception handling

## Project Files
| File | Purpose |
|------|---------|
| `RailwayManagement.java` | Source code |
| `Info.txt` | Train data |
| `Tickets.txt` | Saved bookings (created automatically) |

Each line of `Info.txt` follows this format:
```
TrainNumber,TrainName,SourceCity,DestinationCity,Departure,Arrival,NonAC_Fare,AC_Fare
```

## How to Run
You need the Java Development Kit (JDK) installed.
```
javac RailwayManagement.java
java RailwayManagement
```
Run these commands from the folder containing `Info.txt`.

## Limitations
- Seat availability is not tracked
- Passenger details are stored as plain text, so use only made-up data
- Ticket cancellation is not supported

## Author
Md. Arshay Alam

## License
This project is licensed under the MIT License.
