graph TD;
    User["👤 User"] -->|Provides location| View["🖥️ HomeScreen (UI)"];
    View -->|Requests data| ViewModel["🧩 FrostViewModel"];

    ViewModel -->|Fetches location| GeoLocSrc["📍 GeoLocSrc"];
    GeoLocSrc -->|Returns coordinates| ViewModel;

    ViewModel -->|Fetches weather data| FrostRepo["🌨️ FrostRepo"];
    FrostRepo -->|Uses coordinates| FrostAPI["☁️ FrostDataSrc"];
    
    FrostAPI -->|Returns weather data| FrostRepo;
    FrostRepo -->|Returns weather data| ViewModel;
    
    ViewModel -->|Updates UI| View;
