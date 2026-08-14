# System rekomendacji muzyki

Aplikacja webowa wykorzystująca **hybrydowy system rekomendacji muzyki**, łączący podejście **content-based** oraz **collaborative filtering**.

Projekt został zrealizowany w ramach pracy magisterskiej na **Polsko-Japońskiej Akademii Technik Komputerowych w Warszawie**.

**Backend:** Java 17, Spring Boot, JPA/Hibernate
**Baza danych:** PostgreSQL
**Frontend:** React
**Autoryzacja:** JWT


## Funkcjonalności

* Rejestracja i logowanie użytkowników
* Wybór algorytmu rekomendacji
* Ocena utworów
* Generowanie rekomendacji muzycznych
* Odtwarzanie podglądu rekomendowanych utworów
* Zapisywanie playlist


## Uruchomienie

### Wymagania

* Java 17
* Node.js
* PostgreSQL

### Dane

Aplikacja wykorzystuje dane z publicznego zbioru [Million Song Dataset + Spotify + Last.fm](https://www.kaggle.com/datasets/undefinenull/million-song-dataset-spotify-lastfm).

Przed uruchomieniem aplikacji należy pobrać wymagane dane i umieścić pliki:

```text
data/
├── tracks.csv
└── user_listening_history.csv
```

w katalogu głównym projektu.

### Backend

1. Utwórz bazę danych PostgreSQL.
2. Skonfiguruj połączenie z bazą danych oraz klucz JWT w `application.yaml`.
3. Uruchom aplikację Spring Boot.

### Frontend

```bash
cd frontend
npm install
npm run dev
```
