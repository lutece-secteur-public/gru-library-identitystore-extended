![](https://dev.lutece.paris.fr/jenkins/buildStatus/icon?job=library-identitystore-extended-deploy)
[![Alerte](https://dev.lutece.paris.fr/sonar/api/project_badges/measure?project=fr.paris.lutece.plugins%3Alibrary-identitystore-extended&metric=alert_status)](https://dev.lutece.paris.fr/sonar/dashboard?id=fr.paris.lutece.plugins%3Alibrary-identitystore-extended)
[![Line of code](https://dev.lutece.paris.fr/sonar/api/project_badges/measure?project=fr.paris.lutece.plugins%3Alibrary-identitystore-extended&metric=ncloc)](https://dev.lutece.paris.fr/sonar/dashboard?id=fr.paris.lutece.plugins%3Alibrary-identitystore-extended)
[![Coverage](https://dev.lutece.paris.fr/sonar/api/project_badges/measure?project=fr.paris.lutece.plugins%3Alibrary-identitystore-extended&metric=coverage)](https://dev.lutece.paris.fr/sonar/dashboard?id=fr.paris.lutece.plugins%3Alibrary-identitystore-extended)

# Librairie Identitystore

## Introduction

Cette librairie fournit des services étendus pour communiquer avec l'API REST d'Identity Store.

Il s'agit d'une extension de la Librairie Identitystore, fournissant des services supplémentaires et plus avancés.

Pour plus d'information, la documentation de la Librairie Identitystore est disponible sur le [wiki officiel](https://lutece.paris.fr/support/wiki/gru-library-identitystore-v3.html).

## Services

Tous les services fournis par la librairie de base sont disponibles dans cette version étendue. Pour avoir accès aux fonctions étendues des services `IdentityService` et `ServiceContractService` , il suffit de les remplacer par `IdentityServiceExtended` et `ServiceContractServiceExtended` respectivement. Leurs configurations et fonctionnements sont les mêmes.

Un nouveau service `fr.paris.lutece.plugins.identitystore.v3.web.service.ReferentialService` est disponible, fournissant les méthodes permettant d'accéder aux données du référentiel.

Ces m&eacute;thodes sont implémentées par le service de transport REST `fr.paris.lutece.plugins.identitystore.v3.web.rs.service.ReferentialTransportRest` .

Il requiert une impl&eacute;mentation de `fr.paris.lutece.plugins.identitystore.v3.web.service.IReferentialTransportProvider` pour d&eacute;finir le transport HTTP. Deux impl&eacute;mentations de cette interface sont pr&eacute;sentes dans cette librairie :
 
*  `fr.paris.lutece.plugins.identitystore.v3.web.rs.service.HttpAccessTransport` , qui utilise des requ&ecirc;tes simples
*  `fr.paris.lutece.plugins.identitystore.v3.web.rs.service.HttpApiManagerAccessTransport` , qui utilise l'ApiManager pour s&eacute;curiser les requ&ecirc;tes&agrave; l'API (en utilisant des tokens)


Ces deux impl&eacute;mentations ont besoin de la d&eacute;finition de l'URL vers le service d'Identity Store.
 
*  `apiEndPointUrl` , l'URL de l'endpoint de l'Identity store.


Pour utiliser `HttpApiManagerAccessTransport` , deux paramètres supplémentaires sont requis:
 
*  `accessManagerEndPointUrl` , l'URL de l'endpoint de l'API manager pour récupérer le token.
*  `accessManagerCredentials` , les credentials permettant d'accéder à l'API manager pour récupérer le token.


## Configuration avec CDI (Lutece 8)

Lutece 8 ne lit plus les fichiers de contexte Spring. La librairie ne déclare aucun bean : le plugin qui l'utilise produit le sien, avec un producteur CDI. On construit le transport HTTP (`HttpAccessTransport` ou `HttpApiManagerAccessTransport`) avec les URL lues dans la configuration, puis le transport REST `IdentityTransportRest`, puis le service `IdentityServiceExtended` (de même `ServiceContractServiceExtended` avec `ServiceContractTransportRest`, `ReferentialService` avec `ReferentialTransportRest`) :
```

@ApplicationScoped
public class MyPluginBeansProducer
{
    @Produces
    @ApplicationScoped
    @Named( "myplugin.identitystore.service" )
    public IdentityServiceExtended produceIdentityService(
            @ConfigProperty( name = "myplugin.identitystore.ApiEndPointUrl" ) String strApiEndPointUrl )
    {
        HttpAccessTransport httpTransport = new HttpAccessTransport( );
        httpTransport.setApiEndPointUrl( strApiEndPointUrl );

        return new IdentityServiceExtended( new IdentityTransportRest( httpTransport ) );
    }
}
                        
```


Injectez le service par son nom. Plusieurs plugins d'une même webapp produisent un bean de type `IdentityService` : une injection sans `@Named` est ambiguë.
```

@Inject
@Named( "myplugin.identitystore.service" )
private IdentityServiceExtended _identityService;

// in a static context (a Home, a static utility)
IdentityServiceExtended identityService = CdiHelper.getReference( IdentityServiceExtended.class, "myplugin.identitystore.service" );
                        
```


## Configuration dans le code Java

Le service peut&ecirc;tre directement cr&eacute;&eacute; dans le code Java. Voici un exemple avec le transport HTTP `HttpApiManagerAccessTransport` (le m&ecirc;me m&eacute;canisme peut&ecirc;tre appliqu&eacute; pour le transport HTTP `HttpAccessTransport` ).

Premi&egrave;rement, d&eacute;finir les cl&eacute;s suivantes dans un fichier de propri&eacute;t&eacute;s :
```

myplugin.identitystore.ApiEndPointUrl=http://mydomain.com/url/to/apimanager/api/identitystore
myplugin.identitystore.accessManagerEndPointUrl=http://mydomain.com/url/to/apimanager/token
myplugin.identitystore.accessManagerCredentials=your_private_key
                        
```


Ensuite, ajouter le code suivant dans le code Java :
```

...
private static final String PROPERTY_GRU_API_ENDPOINT = "myplugin.identitystore.ApiEndPointUrl";
private static final String PROPERTY_GRU_AM_ENDPOINT = "myplugin.identitystore.accessManagerEndPointUrl";
private static final String PROPERTY_GRU_AM_CREDENTIALS = "myplugin.identitystore.accessManagerCredentials";
...

HttpApiManagerAccessTransport httpApiManagerAccessTransport = new HttpApiManagerAccessTransport( )

httpApiManagerAccessTransport.setApiEndPointUrl( AppPropertiesService.getProperty( PROPERTY_GRU_API_ENDPOINT ) );
httpApiManagerAccessTransport.setAccessManagerEndPointUrl( AppPropertiesService.getProperty( PROPERTY_GRU_AM_ENDPOINT ) );
httpApiManagerAccessTransport.setAccessManagerCredentials( AppPropertiesService.getProperty( PROPERTY_GRU_AM_CREDENTIALS ) );

IdentityTransportRest  identityTransport = new IdentityTransportRest( httpApiManagerAccessTransport );

final IdentityServiceExtended identityServiceExtended = new IdentityServiceExtended( identityTransport );
...
                        
```



[Maven documentation and reports](https://dev.lutece.paris.fr/plugins/library-identitystore-extended/)



 *generated by [xdoc2md](https://github.com/lutece-platform/tools-maven-xdoc2md-plugin) - do not edit directly.*