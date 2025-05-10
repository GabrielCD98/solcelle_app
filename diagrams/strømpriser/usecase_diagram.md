
graph TD
    actorUser([Bruker]) 

    usecase1([oppgi kvm.])
    usecase2([Oppgi område])
    usecase3([Henter beregninger])
    usecase4([Viser antall år])
    usecase5([Feilmelding om 0 kwm.])
    usecase6([Melding dersom år > 100 years])

    actorUser --> usecase1
    actorUser --> usecase2
    actorUser --> usecase3
    usecase3 --> usecase5
    usecase3 --> usecase4
    usecase4 --> usecase6
