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
package fr.paris.lutece.plugins.identitystore.v3.web.service;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * A transport provider made of a dynamic proxy: it records the calls it receives and answers null
 */
final class RecordingProxy
{
    private final List<String> _listMethods = new ArrayList<>( );
    private final List<List<Object>> _listArguments = new ArrayList<>( );

    /**
     * Builds the proxy of an interface
     *
     * @param <T>
     *            the interface
     * @param clazz
     *            the class of the interface
     * @return the proxy
     */
    <T> T of( Class<T> clazz )
    {
        return clazz.cast( Proxy.newProxyInstance( clazz.getClassLoader( ), new Class<?> [ ] {
                clazz
        }, ( proxy, method, args ) -> {
            if ( method.isDefault( ) )
            {
                return null;
            }
            _listMethods.add( method.getName( ) );
            _listArguments.add( args == null ? List.of( ) : Arrays.asList( args ) );
            return null;
        } ) );
    }

    /**
     * @return the name of the last method called
     */
    String lastMethod( )
    {
        return _listMethods.get( _listMethods.size( ) - 1 );
    }

    /**
     * @return the arguments of the last call
     */
    List<Object> lastArguments( )
    {
        return _listArguments.get( _listArguments.size( ) - 1 );
    }
}
