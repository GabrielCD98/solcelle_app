%% Aktivitetsdiagram beregning av lønnsomhet
flowchart TD
    A[Start] --> B[Spør bruker om antall kvm]
    B --> C[bruker oppgir antall kvm]
    C --> D[Ber bruker oppgi prisområde]
    D --> E[Bruker oppgir prisområde]
    E --> F[Bruker trykker 'Hent antall år']
    F --> G{Antall kvm = 0?}
    
    G -- Ja --> H[Return]
    G -- Nei --> I[henter prisdata for område]
    I --> J[bregner pris for installasjon gitt antall kwm]
    J --> K[Trekker fra installasjonskostnader]
    K --> L[Beregner antall år til besparelse > installasjonspris]
    L --> M[Returnerer antall år]
    M --> N{Ant år > 100?}
    N -- Ja --> O[Vis: installasjon ikke lønnsomt]
    N -- Nei --> P[Vis: Økonomisk lønnsomt om X år]
    O --> Q[End]
    P --> Q
    H --> Q

