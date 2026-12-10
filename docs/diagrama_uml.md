# Diagrama UML - Proyecto ORM Sakila

```mermaid
classDiagram

    class Entity {
        <<abstract>>
        -Integer id
        +getId()
        +setId()
    }

    class iDatapost {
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

    %% MODELOS

    class Actor {
        -String firstName
        -String lastName
        -LocalDateTime lastUpdate
    }

    class Film {
        -String title
        -String description
        -Integer releaseYear
        -Language language
        -Language originalLanguage
        -Integer rentalDuration
        -BigDecimal rentalRate
        -Integer length
        -BigDecimal replacementCost
        -String rating
        -String specialFeatures
        -LocalDateTime lastUpdate
    }

    class Customer
    class Category
    class Country

    class City {
        -Country country
    }

    class Address {
        -City city
    }

    class Language

    class Store {
        -Staff managerStaff
        -Address address
    }

    class Staff {
        -Address address
        -Store store
    }

    class Inventory {
        -Film film
        -Store store
    }

    class Rental {
        -Inventory inventory
        -Customer customer
        -Staff staff
    }

    class Payment {
        -Customer customer
        -Staff staff
        -Rental rental
    }

    class FilmActor {
        -FilmActorId id
        -Actor actor
        -Film film
    }

    class FilmCategory {
        -FilmCategoryId id
        -Film film
        -Category category
    }

    class FilmText {
        -Film film
    }

    class FilmActorId {
        -Integer actorId
        -Integer filmId
    }

    class FilmCategoryId {
        -Integer filmId
        -Integer categoryId
    }

    %% CONTROLADORES

    class ActorController
    class FilmController
    class CustomerController
    class CategoryController
    class CountryController
    class CityController
    class AddressController
    class LanguageController
    class StoreController
    class StaffController
    class InventoryController
    class RentalController
    class PaymentController
    class FilmActorController
    class FilmCategoryController
    class FilmTextController
    class StatisticsController

    %% VISTAS

    class Main
    class Menu
    class ActorView
    class FilmView
    class CategoryView
    class CustomerView
    class CountryView
    class CityView
    class AddressView
    class LanguageView
    class StoreView
    class StaffView
    class InventoryView
    class RentalView
    class PaymentView
    class FilmActorView
    class FilmCategoryView
    class FilmTextView
    class ExportView
    class StatisticsView

    %% EXPORTADORES

    class CsvExporter
    class JsonExporter

    %% HERENCIA DE LOS MODELOS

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
    Entity <|-- FilmText

    %% INTERFAZ Y CONTEXTO DE DATOS

    iDatapost <|.. DataContext

    %% HERENCIA DE CONTROLADORES

    DataContext <|-- ActorController
    DataContext <|-- FilmController
    DataContext <|-- CustomerController
    DataContext <|-- InventoryController
    DataContext <|-- LanguageController
    DataContext <|-- PaymentController

    %% RELACIONES ENTRE MODELOS

    Film --> Language : idioma
    Film --> Language : idioma original

    City --> Country : pertenece a
    Address --> City : pertenece a

    Customer --> Store : pertenece a
    Customer --> Address : direccion

    Store --> Staff : encargado
    Store --> Address : direccion

    Staff --> Address : direccion
    Staff --> Store : pertenece a

    Inventory --> Film : pelicula
    Inventory --> Store : pertenece a

    Rental --> Inventory : inventario
    Rental --> Customer : cliente
    Rental --> Staff : empleado

    Payment --> Customer : cliente
    Payment --> Staff : empleado
    Payment --> Rental : alquiler

    FilmActor --> Actor : actor
    FilmActor --> Film : pelicula
    FilmActor --> FilmActorId : identificador

    FilmCategory --> Film : pelicula
    FilmCategory --> Category : categoria
    FilmCategory --> FilmCategoryId : identificador

    FilmText --> Film : pelicula

    %% CONTROLADORES Y MODELOS

    ActorController --> Actor
    FilmController --> Film
    CustomerController --> Customer
    CategoryController --> Category
    CountryController --> Country
    CityController --> City
    AddressController --> Address
    LanguageController --> Language
    StoreController --> Store
    StaffController --> Staff
    InventoryController --> Inventory
    RentalController --> Rental
    PaymentController --> Payment
    FilmActorController --> FilmActor
    FilmCategoryController --> FilmCategory
    FilmTextController --> FilmText

    %% CONEXION A LA BASE DE DATOS

    ActorController --> DatabaseConnection
    FilmController --> DatabaseConnection
    CustomerController --> DatabaseConnection
    CategoryController --> DatabaseConnection
    CountryController --> DatabaseConnection
    CityController --> DatabaseConnection
    AddressController --> DatabaseConnection
    LanguageController --> DatabaseConnection
    StoreController --> DatabaseConnection
    StaffController --> DatabaseConnection
    InventoryController --> DatabaseConnection
    RentalController --> DatabaseConnection
    PaymentController --> DatabaseConnection
    StatisticsController --> DatabaseConnection

    %% VISTAS Y CONTROLADORES

    ActorView --> ActorController
    FilmView --> FilmController
    CategoryView --> CategoryController
    CustomerView --> CustomerController
    CountryView --> CountryController
    CityView --> CityController
    AddressView --> AddressController
    LanguageView --> LanguageController
    StoreView --> StoreController
    StaffView --> StaffController
    InventoryView --> InventoryController
    RentalView --> RentalController
    PaymentView --> PaymentController
    FilmActorView --> FilmActorController
    FilmCategoryView --> FilmCategoryController
    FilmTextView --> FilmTextController

    %% ESTADISTICAS Y EXPORTACION

    StatisticsView --> StatisticsController
    ExportView --> CsvExporter
    ExportView --> JsonExporter

    %% CLASE PRINCIPAL Y MENU

    Main --> Menu
    Main --> DatabaseConnection

    Main --> ActorView
    Main --> FilmView
    Main --> CategoryView
    Main --> CustomerView
    Main --> CountryView
    Main --> CityView
    Main --> AddressView
    Main --> LanguageView
    Main --> StoreView
    Main --> StaffView
    Main --> InventoryView
    Main --> RentalView
    Main --> PaymentView
    Main --> FilmActorView
    Main --> FilmCategoryView
    Main --> FilmTextView
    Main --> ExportView
    Main --> StatisticsView
```
