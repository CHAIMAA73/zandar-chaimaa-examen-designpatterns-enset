# Examen Design Patterns : gestion des expéditions de colis

**Réalisé par :** Chaimaa Zandar, GLSID3, ENSET Mohammedia
**Encadrant :** Pr. Mohamed YOUSSFI

Application Java de gestion des expéditions de colis d'une entreprise de logistique. Une expédition concerne un colis et suit un itinéraire composé de tronçons entre des sites (dépôts, centres de tri, points relais). Le coût de chaque tronçon dépend d'une politique tarifaire et d'options facultatives. L'expédition passe par les états Préparation, En transit et Livrée, et les composants abonnés sont notifiés à chaque changement d'état. La journalisation et le contrôle d'accès sont réalisés par des aspects AspectJ, et une interface JavaFX permet d'utiliser toute l'application.

## Technologies

- Java 17, Maven
- AspectJ 1.9.22 (tissage à la compilation avec `aspectj-maven-plugin`)
- JavaFX 21

## Structure du projet

```
src/main/java/ma/enset
├── model
│   ├── Site, TypeSite, Colis, Expedition, ReseauSites
│   ├── EtatExpedition, EtatPreparation, EtatEnTransit, EtatLivree
│   ├── tarif        PolitiqueTarifaire, TarifStandard, TarifExpress,
│   │                AncienCalculateur, AncienCalculateurAdapter,
│   │                TypePolitique, PolitiqueTarifaireFactory
│   ├── troncon      Troncon, TronconSimple, OptionTroncon,
│   │                SuiviRenforce, ManutentionSpeciale, TronconBuilder
│   └── observer     ExpeditionObserver, TableauDeBord, ServiceInformationClient
├── aspects          LogAspect, SecurityAspect, SecuredBy, SecurityContext
├── ui               ExpeditionApp (interface JavaFX)
└── Main*            programmes de test de chaque étape
src/main/resources/ma/enset/ui/style.css
captures/            captures des tests et diagramme de classes
```

## Conception : diagramme de classes

![Diagramme de classes](captures/diagramme-classes.png)

*Figure 1 : Diagramme de classes UML avec les design patterns*

| Pattern | Classes | Rôle dans le modèle |
|---|---|---|
| Strategy | `PolitiqueTarifaire`, `TarifStandard`, `TarifExpress` | Le calcul du coût d'un tronçon dépend de la politique choisie, qu'on peut changer sans modifier le tronçon. |
| Adapter | `AncienCalculateurAdapter` → `AncienCalculateur` | Réutilise l'ancien calculateur (grammes, centimes) comme une politique tarifaire normale (kg, DH). |
| Decorator | `OptionTroncon`, `SuiviRenforce` (+3 DH), `ManutentionSpeciale` (+7 DH) | Ajoute des options cumulables au coût d'un tronçon sans créer une sous-classe par combinaison. |
| State | `EtatExpedition`, `EtatPreparation`, `EtatEnTransit`, `EtatLivree` | Chaque état décide des opérations autorisées. Une opération refusée laisse l'état inchangé. |
| Observer | `ExpeditionObserver`, `TableauDeBord`, `ServiceInformationClient` | Les abonnés sont notifiés uniquement après un changement d'état réussi. |
| AOP (aspects) | `LogAspect`, `SecurityAspect`, `@SecuredBy`, `SecurityContext` | Journalisation des appels du modèle et contrôle d'accès par rôle, sans modifier le code métier. |

**Règles de tarification**
- Standard : 5 + 0,08 × distance + 1,5 × poids
- Express : 10 + 0,12 × distance + 2 × poids
- Ancien calculateur (en centimes) : 800 + 10 × distance + 0,12 × poids en grammes

## Lancer l'application

Les aspects sont tissés par le compilateur AspectJ. Il faut donc compiler avec Maven et ne pas lancer avec le bouton Run d'IntelliJ, qui recompilerait les classes sans les aspects.

**Programmes de test**

1. Compiler : Maven → Lifecycle → `clean` puis `compile`.
2. Exécuter dans le terminal :

```powershell
chcp 65001
& "$env:USERPROFILE\.jdks\temurin-17.0.21.1-1\bin\java.exe" "-Dsun.stdout.encoding=UTF-8" -cp "target\classes;$env:USERPROFILE\.m2\repository\org\aspectj\aspectjrt\1.9.22\aspectjrt-1.9.22.jar" ma.enset.MainExpedition
```

Remplacer `MainExpedition` par le programme voulu : `MainModele`, `MainTarif`, `MainTroncon`, `MainObserver`, `MainAspects`, `MainSecurite`, `MainAmeliorations`.

**Interface graphique**

```
mvn clean compile javafx:run
```

**Utilisateurs de test**

| Utilisateur | Mot de passe | Rôle |
|---|---|---|
| agent1 | 1234 | AGENT : peut expédier et confirmer la livraison |
| client1 | 1234 | CLIENT : accès refusé à ces deux opérations |

## Tests

### Modèle : sites, colis et validations

![Modèle](captures/etape2-modele.png)

*Figure 2 : Création des sites et des colis, avec refus des données invalides*

### Strategy et Adapter : politiques tarifaires

![Tarifs](captures/etape3-tarifs.png)

*Figure 3 : Coût d'un colis de 4,5 kg sur 90 km : Standard 18,95 DH, Express 29,80 DH, ancien calculateur adapté 22,40 DH*

### Decorator : tronçons et options

![Tronçons](captures/etape4-troncons.png)

*Figure 4 : Options cumulables sur un tronçon (suivi renforcé +3 DH, manutention spéciale +7 DH)*

### State : cycle de vie d'une expédition

![State](captures/etape5-expedition-state.png)

*Figure 5 : Itinéraire chaîné, coût estimé de 64,95 DH et transitions Préparation, En transit, Livrée avec refus des opérations interdites*

### Observer : notifications des changements d'état

![Observer](captures/etape6-observer.png)

*Figure 6 : Le tableau de bord et le service client sont notifiés uniquement après un changement d'état réussi*

### Aspect de journalisation

![Journalisation](captures/etape7-log.png)

*Figure 7 : Journalisation des succès et des exceptions des méthodes du modèle*

### Aspect de contrôle d'accès

![Sécurité](captures/etape8-securite.png)

*Figure 8 : Expédier et confirmer la livraison sont refusés sans connexion et pour le rôle CLIENT, et autorisés pour le rôle AGENT*

### Interface graphique JavaFX

![Itinéraire](captures/etape9-ihm-itineraire.png)

*Figure 9 : Ajout des tronçons, refus d'un tronçon mal chaîné et coût estimé de 64,95 DH*

![Refus sécurité](captures/etape9-ihm-refus-securite.png)

*Figure 10 : Action refusée par l'aspect de sécurité pour l'utilisateur client1*

![En transit](captures/etape9-ihm-transit.png)

*Figure 11 : Expédition par agent1, passage à l'état En transit et notification*

![Livrée](captures/etape9-ihm-livree.png)

*Figure 12 : Confirmation de la livraison, état Livrée et refus d'une nouvelle expédition*

## Améliorations proposées

| Pattern | Classe | Justification |
|---|---|---|
| Singleton | `ReseauSites` | Un seul catalogue des sites du réseau, partagé par toute l'application. On évite les doublons et les sites créés à plusieurs endroits. |
| Factory | `PolitiqueTarifaireFactory`, `TypePolitique` | La création des politiques est centralisée. Le client ne connaît plus les classes concrètes ni la construction de l'adaptateur, et une nouvelle politique s'ajoute à un seul endroit. |
| Builder | `TronconBuilder` | Construction lisible d'un tronçon et de ses options, au lieu d'imbriquer les décorateurs à la main. |

![Singleton](captures/etape11-singleton.png)

*Figure 13 : Singleton : une seule instance du réseau et refus d'un site en double*

![Factory](captures/etape11-factory.png)

*Figure 14 : Factory : création des trois politiques et refus d'une politique inconnue*

![Builder](captures/etape11-builder.png)

*Figure 15 : Builder : construction des tronçons avec options et refus d'un tronçon sans distance*
 