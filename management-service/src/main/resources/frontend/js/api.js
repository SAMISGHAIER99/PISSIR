"use strict";

import casello from './Casello.js';
//import allenamento from './allenamento.js';



    //-----------------------------------------------------------
   export async function  getCaselli ()  {
        //let trainers = [];
        const response = await fetch("http://localhost:9090/api/caselli");
        const caselliJson = await response.json();

        if (response.ok) {
            return caselliJson.map((ex) => casello.from(ex));
        }
        else
            throw response;

    }

    

   export async function addTrainer(data) {
        const response = await fetch("/api/trainers", {
            method: 'POST',
            body: data,
        });

        if (response.ok) {
            return;
        }
        else {
            const respJson = await response.json();
            throw respJson;
        }

    }

   

    //--------seguiti
    export async function deleteFollow(userID,schedaID) {
        
        let response = await fetch(`/api/deletefollow`, {
            method: 'Delete',
            headers:{
                'Content-Type':'application/json',
            },
            body: JSON.stringify({userID,schedaID}),

        })
        if (!response.ok) {
            try {
                const errDetail = await response.json();
                throw errDetail.message;
            }
            catch (err) {
                throw err;
            }
        }
        
    }

    export async function checkFollows(userID,schedaID) {
       // console.log(userID + "sono nella funzionnen api");
        //console.log(schedaID)

        let response = await fetch(`/api/checkfollow`, {
            method: 'POST',
            headers:{
                'Content-Type':'application/json',
            },
            body: JSON.stringify({userID,schedaID}),

        })
        if(response.ok) {
            const res = await response.json();
            //console.log(res);
            //return res; mi dava prblemi il la condizione 
            return res.status;
        }
        else {
            try {
                const errDetail = await response.json();
                throw errDetail.message;
            }
            catch(err) {
                throw err;
            }
        }
        
    }

    export async function  addFollow (userID,schedaID)  {
        
        let response = await fetch('/api/allenamenti/seguiti', {
            method: 'POST',
            headers:{
                'Content-Type':'application/json',
            },
            body: JSON.stringify({userID,schedaID}),

        })

        if(response.ok) {
            const res = response.json();
            //return res; mi dava prblemi il la condizione 
            return true;
        }
        else {
            try {
                
                const errDetail = await response.json();
                throw errDetail;
            }
            catch(err) {
                if(Array.isArray(err)) {
                    let errors = '';
                    err.forEach((e, i) => errors += `${i}. ${e.msg} for '${e.param}', `);
                    throw `Error: ${errors}`;
                }
                else
                    throw 'Error: cannot parse server response';
            }
        }
}

    //-----allenamenti

    export async function  getallenamenti (pt_id)  {
        //let trainers = [];
        const response = await fetch(`/api/trainers/${pt_id}/allenamenti`);
        const allenamentoJson = await response.json();

        if (response.ok) {
           
            return allenamentoJson.map((ex) => allenamento.from(ex));
        }
        else
            throw response;

    }

    export async function  getallenamentiPreferiti (userID)  {
        //let trainers = [];
        const response = await fetch(`/api/trainers/allenamenti/seguiti/${userID}`);
        console.log(userID)
        const allenamentoJson = await response.json();
        if (response.ok) {
           
            //console.log(response.ok)
            return allenamentoJson.map((ex) => allenamento.from(ex));
        }
        else
            throw response;

    }

    export async function addAllenamento(data){
        //console.log(data)
        const response = await fetch("/api/allenamenti",{
            method: 'POST',
            body: data,
        });

        if (response.ok) {
            return;
        }
        else {
            const respJson = await response.json();
            throw respJson;
        }
    }

    export async function eliminaAllenamento(id_allenamento) {
        let response = await fetch('/api/allenamento/elimina', {
            method: 'DELETE',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({ id_allenamento }),
        });
    
        if (!response.ok) {
            try {
                const errDetail = await response.json();
                throw errDetail.message;
            }
            catch (err) {
                throw err;
            }
        }
    }

  

//-----------utenti
    export async function addUser(nome,cognome,email,password,username, ruolo){
        let response = await fetch('/api/registrazione', {
            method: 'POST',
            headers:{
                'Content-Type':'application/json',
            },
            body: JSON.stringify({nome,cognome,email,password, username,role: ruolo}),
        });
        
        if(response.ok) {
            const res = response.json();
            return res;
            
        }
        else {
            try {
                
                const errDetail = await response.json();
                throw errDetail;
            }
            catch(err) {
                if(Array.isArray(err)) {
                    let errors = '';
                    err.forEach((e, i) => errors += `${i}. ${e.msg} for '${e.param}', `);
                    throw `Error: ${errors}`;
                }
                else
                    throw 'Error: cannot parse server response';
            }
        }
    }

 
/**
 * ritorna i dati dell'utente che ha fatto il login
 * @param {*} user 
 * @returns 
 
*/
    export async function getUtente (user ){
        try{
            let response = await fetch('/api/getUtente', {
                method: 'POST',
                headers:{
                    'Content-Type':'application/json',
                },
                body: JSON.stringify({user}),
            });
            
            if(response.ok) {
                const userDati=await response.json();
    
                return userDati;
            }
            else {
                try {
                    const errDetail = await response.json();
                    throw errDetail.message;
                }
                catch(err) {
                    throw err;
                    
                }
             }
        
        } catch(error){
            throw error;
        }
    };


/**
     * Ritorna i dati dell'utente che ha fatto il login
     * @returns {Promise<any>}
     */
    export async function getUserData(){
        let response=await fetch('/api/userData');
        const userJson=await response.json();
        if(response.ok){
            return userJson;
        } else{
            throw 'Errore con i dati utente';
        }
    };
    

      /**
     * Perform the login
     */
      export async function doLogin (username, password) {
      
        let response = await fetch('/api/sessions', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
           
            body: JSON.stringify({username, password}),
        });
        if(response.ok) {
            const username = await response.json();
            //console.log(username);
            //console.log(password);
            return username;
        }
        else {
            try {
                const errDetail = await response.json();
                throw errDetail.message;
            }
            catch(err) {
                throw err;
            }
        }
    }

    /**
     * Perform the logout
     */
    export async function  doLogout  ()  {
        await fetch('/api/sessions/current', { method: 'DELETE' });
    }
    

     

   

