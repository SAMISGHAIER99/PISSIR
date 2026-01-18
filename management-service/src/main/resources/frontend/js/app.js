"use strict";

import page from '//unpkg.com/page/page.mjs';
import { veicoloTemplate } from "./templates/veicolo.js";
import { sceltaTemplate } from "./templates/scelta.js";
import * as Api from "./api.js";

class App {

  constructor(appContainer, navLinks) {
    //riferimento ai container 
    this.appContainer = appContainer;
    this.navLinks = navLinks;
    //this.logoutLink = document.querySelector('#logout'); da implementare ancora 
    /* page('/',async()=>{
      if(this.isLoggedin()){

      }

     })*/

    //page per il funzionamento die caselli visualizzazione ecc
    page('/getAllCaselli'),async () =>{
      //this.appContainer.innerHTML="";
     // this.appContainer.innerHTML= this.showAllCaselli();
      console.log(await Api.getAllCaselli())
    }
    
  }

  async showAllCaselli(){
    const caselli = document.querySelector("#caselli");
    caselli.innerHTML="";

  }

  isLoggedIn = () => {
        return localStorage.getItem('user') !== null;
    }

    /**
     * Perform the logout
     */
    logout = async () => {
        await Api.doLogout();
        //this.navLinks.classList.add('invisible')
        this.navLinks.innerHTML = createNavLinkspre();
        document.querySelector('#pt').innerHTML = "";
        localStorage.clear();

        page.redirect('/login');
    }

  
}
export default App;