
# Diagrama UML - Proyecto ORM Sakila

```mermaid
classDiagram

    class Entity {
        <<abstract>>
        -int id
        +getId()
        +setId()
    }

    class IDatapost {
        <<interface>>
        +post()
        +get(id)
        +get()
        +get(campo, valor)
        +put()
        +delete()
    }

    class DataContext {
        <<abstract>>
        +post()
        +get()
        +put()
        +delete()
    }

    class DatabaseConnection {
        -String URL
        -String USER
        -String PASSWORD
        +getConnection()
    }

    class Actor {
        -String firstName
        -String lastName
        -LocalDateTime lastUpdate
    }

    class Film {
        -String title
        -String description
        -int releaseYear
    }

    class Customer
    class Category
    class Country
    class City
    class Address
    class Language
    class Store
    class Staff
    class Inventory
    class Rental
    class Payment
    class FilmActor
    class FilmCategory
    class FilmText

    class ActorController
    class FilmController
    class CustomerController
    class StatisticsController

    class ActorView
    class FilmView
    class ExportView
    class StatisticsView

    class CsvExporter
    class JsonExporter

    Entity <|-- Actor
    Entity <|-- Film
    Entity <|-- Customer
    Entity <|-- Category
    Entity <|-- Country
    Entity <|-- City
    Entity <|-- Address
    Entity <|-- Language
    Entity <|-- Store
    Entity <|-- Staff
    Entity <|-- Inventory
    Entity <|-- Rental
    Entity <|-- Payment
    Entity <|-- FilmActor
    Entity <|-- FilmCategory
    Entity <|-- FilmText

    IDatapost <|.. DataContext

    DataContext <|-- ActorController
    DataContext <|-- FilmController
    DataContext <|-- CustomerController

    ActorController --> Actor
    FilmController --> Film
    CustomerController --> Customer

    ActorView --> ActorController
    FilmView --> FilmController
    StatisticsView --> StatisticsController
    ExportView --> CsvExporter
    ExportView --> JsonExporter

    ActorController --> DatabaseConnection
    FilmController --> DatabaseConnection
    StatisticsController --> DatabaseConnection
```
