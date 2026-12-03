/*
 * Copyright (c) 2002-2026, City of Paris
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions
 * are met:
 *
 *  1. Redistributions of source code must retain the above copyright notice
 *     and the following disclaimer.
 *
 *  2. Redistributions in binary form must reproduce the above copyright notice
 *     and the following disclaimer in the documentation and/or other materials
 *     provided with the distribution.
 *
 *  3. Neither the name of 'Mairie de Paris' nor 'Lutece' nor the names of its
 *     contributors may be used to endorse or promote products derived from
 *     this software without specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS"
 * AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
 * IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
 * ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDERS OR CONTRIBUTORS BE
 * LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR
 * CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF
 * SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS
 * INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN
 * CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE)
 * ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE
 * POSSIBILITY OF SUCH DAMAGE.
 *
 * License 1.0
 */
package fr.paris.lutece.plugins.identitystore.v3.web.rs.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import fr.paris.lutece.plugins.identitystore.v3.business.IHttpTransportProvider;
import fr.paris.lutece.plugins.identitystore.v3.web.rs.dto.common.AuthorType;
import fr.paris.lutece.plugins.identitystore.v3.web.rs.dto.common.RequestAuthor;
import fr.paris.lutece.plugins.identitystore.web.exception.IdentityStoreException;

/**
 * The referential transport builds the URL and the headers of the identity store API
 */
public class ReferentialTransportRestTest
{
    private static final String END_POINT = "http://identitystore.test/api";

    private final List<String> _listUrls = new ArrayList<>( );
    private final List<Map<String, String>> _listHeaders = new ArrayList<>( );

    @SuppressWarnings( "unchecked" )
    private IHttpTransportProvider httpTransport( )
    {
        return (IHttpTransportProvider) Proxy.newProxyInstance( getClass( ).getClassLoader( ), new Class<?> [ ] {
                IHttpTransportProvider.class
        }, ( proxy, method, args ) -> {
            switch( method.getName( ) )
            {
                case "getApiEndPointUrl":
                    return END_POINT;
                case "doGet":
                    _listUrls.add( (String) args [0] );
                    _listHeaders.add( (Map<String, String>) args [2] );
                    return null;
                default:
                    return null;
            }
        } );
    }

    private static RequestAuthor author( )
    {
        RequestAuthor author = new RequestAuthor( );
        author.setName( "e2e" );
        author.setType( AuthorType.admin );
        return author;
    }

    @Test
    public void testUrlsAndHeaders( ) throws IdentityStoreException
    {
        ReferentialTransportRest transport = new ReferentialTransportRest( httpTransport( ) );

        transport.getProcessList( "CLIENT", author( ) );
        transport.getLevelList( "CLIENT", author( ) );
        transport.getAttributeKeyList( "CLIENT", author( ) );

        assertEquals( List.of( END_POINT + "/identity/v3/referential/processus", END_POINT + "/identity/v3/referential/level",
                END_POINT + "/identity/v3/referential/attributes" ), _listUrls );
        assertEquals( Map.of( "client_code", "CLIENT", "author_name", "e2e", "author_type", "admin" ), _listHeaders.get( 0 ) );
    }

    @Test
    public void testCustomIdentityPath( ) throws IdentityStoreException
    {
        new ReferentialTransportRest( httpTransport( ), "/custom" ).getLevelList( "CLIENT", author( ) );

        assertTrue( _listUrls.get( 0 ).startsWith( END_POINT + "/custom/v3/" ) );
    }

    @Test
    public void testMissingClientCodeRefusedBeforeAnyCall( )
    {
        ReferentialTransportRest transport = new ReferentialTransportRest( httpTransport( ) );

        assertThrows( IdentityStoreException.class, ( ) -> transport.getProcessList( "", author( ) ) );
        assertTrue( _listUrls.isEmpty( ), "nothing is sent without a client code" );
    }
}
