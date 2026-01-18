"use strict";

class Casello {

    constructor(ID,Casello) {
        this.userID=userID;
        this.Casello=Casello;
    }

    static from(json) {
        const e = Object.assign(new Casello(), json);
        return e;
    }
}


export default Casello;