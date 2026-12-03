![](https://dev.lutece.paris.fr/jenkins/buildStatus/icon?job=library-identitystore-extended-deploy)
[![Alerte](https://dev.lutece.paris.fr/sonar/api/project_badges/measure?project=fr.paris.lutece.plugins%3Alibrary-identitystore-extended&metric=alert_status)](https://dev.lutece.paris.fr/sonar/dashboard?id=fr.paris.lutece.plugins%3Alibrary-identitystore-extended)
[![Line of code](https://dev.lutece.paris.fr/sonar/api/project_badges/measure?project=fr.paris.lutece.plugins%3Alibrary-identitystore-extended&metric=ncloc)](https://dev.lutece.paris.fr/sonar/dashboard?id=fr.paris.lutece.plugins%3Alibrary-identitystore-extended)
[![Coverage](https://dev.lutece.paris.fr/sonar/api/project_badges/measure?project=fr.paris.lutece.plugins%3Alibrary-identitystore-extended&metric=coverage)](https://dev.lutece.paris.fr/sonar/dashboard?id=fr.paris.lutece.plugins%3Alibrary-identitystore-extended)

# Library Identitystore

## Introduction

This library provides services to communicate with Identity Store REST API.

This is an extension of the Identitystore Librairy, providing additionnal and more advanced services.

Further information can be found on the [Identitystore Librairy official wiki](https://lutece.paris.fr/support/wiki/gru-library-identitystore-v3.html).

## Services

All services provided by the parent librairy are available in this extended version. To be able to access the extended functions of `IdentityService` and `ServiceContractService` , just use `IdentityServiceExtended` and `ServiceContractServiceExtended` instead. Their configuration and usage remain the same.

A new service `fr.paris.lutece.plugins.identitystore.v3.web.service.ReferentialService` is available, which provides methods to access the referential data.

These methods are implemented in the rest transport `fr.paris.lutece.plugins.identitystore.v3.web.rs.service.ReferentialTransportRest` .

It requires an implementation of `fr.paris.lutece.plugins.identitystore.v3.business.IHttpTransportProvider` to define the HTTP transport. Two implementations of this interface are provided in the library :
 
*  `fr.paris.lutece.plugins.identitystore.v3.web.rs.service.HttpAccessTransport` , which uses simple requests
*  `fr.paris.lutece.plugins.identitystore.v3.web.rs.service.HttpApiManagerAccessTransport` , which calls endpoints through an ApiManager in order to secure requests to the API (by using tokens)


Both implementations require URL definition of the Identity Store service end point.
 
*  `apiEndPointUrl` , the URL to the Identity store endpoint.


When using `HttpApiManagerAccessTransport` , two extra parameters are required:
 
*  `accessManagerEndPointUrl` , the URL to the API manager token endpoint.
*  `accessManagerCredentials` , the credentials to access the API manager token endpoint.


## Configuration with CDI (Lutece 8)

Lutece 8 no longer reads Spring context files. The library declares no bean: the plugin that uses it produces its own, with a CDI producer. The HTTP transport (`HttpAccessTransport` or `HttpApiManagerAccessTransport`) is built with the URLs read from the configuration, then the rest transport `IdentityTransportRest`, then the service `IdentityServiceExtended` (`ServiceContractServiceExtended` with `ServiceContractTransportRest`, `ReferentialService` with `ReferentialTransportRest`, the same way):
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


Inject the service with its name. Several plugins of a webapp produce a bean of type `IdentityService`: an injection without `@Named` is ambiguous.
```

@Inject
@Named( "myplugin.identitystore.service" )
private IdentityServiceExtended _identityService;

// in a static context (a Home, a static utility)
IdentityServiceExtended identityService = CdiHelper.getReference( IdentityServiceExtended.class, "myplugin.identitystore.service" );
                        
```


## Configuration in Java code

The service can directly be created in the Java code. Here is an example with the HTTP transport `HttpApiManagerAccessTransport` (the same mechanism can be applied for the HTTP transport `HttpAccessTransport` ).

First, define the following keys in a properties file:
```

myplugin.identitystore.ApiEndPointUrl=http://mydomain.com/url/to/apimanager/api/identitystore
myplugin.identitystore.accessManagerEndPointUrl=http://mydomain.com/url/to/apimanager/token
myplugin.identitystore.accessManagerCredentials=your_private_key
                        
```


Then, add the following code in the Java code:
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

final IdentityServiceExtended identityServiceExt = new IdentityServiceExtended( identityTransport );
...
                        
```



[Maven documentation and reports](https://dev.lutece.paris.fr/plugins/library-identitystore-extended/)



 *generated by [xdoc2md](https://github.com/lutece-platform/tools-maven-xdoc2md-plugin) - do not edit directly.*