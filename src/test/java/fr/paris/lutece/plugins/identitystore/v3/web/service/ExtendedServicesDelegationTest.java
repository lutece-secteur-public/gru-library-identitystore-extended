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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.List;

import org.junit.jupiter.api.Test;

import fr.paris.lutece.plugins.identitystore.v3.web.rs.dto.common.RequestAuthor;
import fr.paris.lutece.plugins.identitystore.v3.web.rs.dto.contract.ServiceContractDto;
import fr.paris.lutece.plugins.identitystore.v3.web.rs.dto.crud.IdentityChangeRequest;
import fr.paris.lutece.plugins.identitystore.v3.web.rs.dto.crud.UncertifyIdentityRequest;
import fr.paris.lutece.plugins.identitystore.v3.web.rs.dto.merge.IdentityMergeRequest;
import fr.paris.lutece.plugins.identitystore.v3.web.rs.dto.task.IdentityTaskSearchRequest;
import fr.paris.lutece.plugins.identitystore.v3.web.rs.dto.task.IdentityTaskUpdateStatusRequest;

/**
 * The extended services hand each call to the matching method of their transport provider, with the same arguments
 */
public class ExtendedServicesDelegationTest
{
    private static final String CLIENT_CODE = "TEST";
    private final RequestAuthor _author = new RequestAuthor( );

    @Test
    public void testIdentityServiceExtended( ) throws Exception
    {
        RecordingProxy recorder = new RecordingProxy( );
        IdentityServiceExtended service = new IdentityServiceExtended( recorder.of( IIdentityTransportProvider.class ) );

        IdentityChangeRequest change = new IdentityChangeRequest( );
        service.importIdentity( change, CLIENT_CODE, _author );
        assertEquals( "importIdentity", recorder.lastMethod( ) );
        assertSame( change, recorder.lastArguments( ).get( 0 ) );
        assertEquals( List.of( change, CLIENT_CODE, _author ), recorder.lastArguments( ) );

        IdentityMergeRequest merge = new IdentityMergeRequest( );
        service.mergeIdentities( merge, CLIENT_CODE, _author );
        assertEquals( "mergeIdentities", recorder.lastMethod( ) );
        service.unMergeIdentities( merge, CLIENT_CODE, _author );
        assertEquals( "unMergeIdentities", recorder.lastMethod( ) );

        service.uncertifyIdentity( "CUID", CLIENT_CODE, _author );
        assertEquals( "uncertifyIdentity", recorder.lastMethod( ) );
        assertEquals( List.of( "CUID", CLIENT_CODE, _author ), recorder.lastArguments( ) );

        UncertifyIdentityRequest uncertify = new UncertifyIdentityRequest( );
        service.uncertifyIdentity( uncertify, "CUID", CLIENT_CODE, _author );
        assertEquals( "uncertifyIdentity", recorder.lastMethod( ) );
        assertEquals( List.of( uncertify, "CUID", CLIENT_CODE, _author ), recorder.lastArguments( ) );

        IdentityTaskUpdateStatusRequest updateStatus = new IdentityTaskUpdateStatusRequest( );
        service.updateIdentityTaskStatus( "TASK", updateStatus, CLIENT_CODE, _author );
        assertEquals( "updateIdentityTaskStatus", recorder.lastMethod( ) );
        assertEquals( List.of( "TASK", updateStatus, CLIENT_CODE, _author ), recorder.lastArguments( ) );

        service.getIdentityTask( "TASK", CLIENT_CODE, _author );
        assertEquals( "getIdentityTaskList", recorder.lastMethod( ), "the transport names this call getIdentityTaskList" );

        IdentityTaskSearchRequest search = new IdentityTaskSearchRequest( );
        service.searchIdentityTasks( search, CLIENT_CODE, _author );
        assertEquals( "searchIdentityTasks", recorder.lastMethod( ) );
    }

    @Test
    public void testServiceContractServiceExtended( ) throws Exception
    {
        RecordingProxy recorder = new RecordingProxy( );
        ServiceContractServiceExtended service = new ServiceContractServiceExtended( recorder.of( IServiceContractTransportProvider.class ) );

        service.getServiceContractList( "TARGET", CLIENT_CODE, _author );
        assertEquals( "getServiceContractList", recorder.lastMethod( ) );
        assertEquals( List.of( "TARGET", CLIENT_CODE, _author ), recorder.lastArguments( ) );

        service.getAllServiceContractList( CLIENT_CODE, _author );
        assertEquals( "getAllServiceContractList", recorder.lastMethod( ) );

        service.getServiceContract( 7, CLIENT_CODE, _author );
        assertEquals( "getServiceContract", recorder.lastMethod( ) );

        ServiceContractDto contract = new ServiceContractDto( );
        service.createServiceContract( contract, CLIENT_CODE, _author );
        assertEquals( "createServiceContract", recorder.lastMethod( ) );
        service.updateServiceContract( contract, 7, CLIENT_CODE, _author );
        assertEquals( List.of( contract, 7, CLIENT_CODE, _author ), recorder.lastArguments( ) );
        service.closeServiceContract( contract, 7, CLIENT_CODE, _author );
        assertEquals( "closeServiceContract", recorder.lastMethod( ) );
    }

    @Test
    public void testReferentialService( ) throws Exception
    {
        RecordingProxy recorder = new RecordingProxy( );
        ReferentialService service = new ReferentialService( );
        service.setTransportProvider( recorder.of( IReferentialTransportProvider.class ) );

        service.getProcessList( CLIENT_CODE, _author );
        assertEquals( "getProcessList", recorder.lastMethod( ) );
        service.getLevelList( CLIENT_CODE, _author );
        assertEquals( "getLevelList", recorder.lastMethod( ) );
        service.getAttributeKeyList( CLIENT_CODE, _author );
        assertEquals( "getAttributeKeyList", recorder.lastMethod( ) );
    }
}
