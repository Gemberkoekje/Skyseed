"""The seeds that grow a building."""
from pixels import GRASS, SOIL, art, on_land

ICONS = {}
END = ('1', '2', '2')


def on_grass(name, building):
    ICONS[name] = on_land(name, building, GRASS, SOIL, 'E')


on_grass('hamlet', """
................
.....rr...TT....
....RrrR..tT....
...RrrrrRrtT....
..RrRrrrrrqq....
.RrrrrrrrrrqqQ..
.qAAaaaaaaabQ...
..AFiaVVaiFb.h..
..AIjaNNaIjbhGh.
..AaaaNzaaabhgh.
..FffFNNFfVV.V..
""")
on_grass('woodland_mansion', """
................
...NNNNNNNNNN...
..NTtTTtTTtTkN..
.NTtTTtTTtTTkkN.
.NNNNNNNNNNNNNN.
..VfVVVVVVVVfN..
..VyYVyYVyYVyN..
..VoyVoyVoyVoN..
..fVVVVVVVVVVN..
.hVyYVNkkNyYVNh.
hGVoyVNkkNoyVNgh
""")
on_grass('outpost', """
.......NwWWSS...
.......NWWSWSS..
.......NwWWSS...
...NNNNNNNNN....
...NfNfNfNfN....
....VfVVVVN.....
....VkVfkVN.....
....VfVVVVN.....
..h.NNNNNNN.....
.hG.VfkkVVN.....
.hg.VfkkVVN...h.
""")
on_grass('trade_post', """
................
..RRWWRRWWRRWW..
.RRWWRRWWRRWWqq.
.rrWWrrWWrrWWqq.
.r.Wi.r.Wi.r.iq.
..N..........N..
..N..CC..y...N..
..N.CcclyYz..N..
..FFFFFFFFFFFF..
..VfVVfVVfVVfN..
..VfVVfVVfVVfN..
""")
on_grass('village_center', """
................
.......NN.......
.....NNffNN.....
...NNffFFffNN...
..NffFFffFFffN..
...FN.zyz.NV....
...FV.yYz..V....
...FV.yyz..V....
...FVzyyzz.V....
...FV..Z...V....
..SsssssssttTT..
""")
on_grass('pasture', """
................
................
..Ab........bB..
..EVFFwwwVVVE...
...FFFwwwVVV....
...FKFwwwVKV....
...FFFwwwVVV....
....mMmmmmn.....
.F..mQmmmQn..F..
.FFFFFFFFFFFFFF.
.V..V..VV..V..V.
""")
on_grass('poultry', """
................
......rr........
.....rRrr.......
.....wwwW.......
....wwKwwW......
..OOwwwwWW......
..oorwwwWwW...w.
....rwwwwWwwwWW.
.F...wwwWWWwWi..
.FFFFFFFFFFFFFF.
.V..V..VV..V..V.
""")
on_grass('wool_farm', """
................
.....wwWww......
...wwWwwwWww....
..wWwwwwwwwWw...
..wMMMMMMMWwW...
...MKMMMKMnwW...
...MMMnMMMnWW...
...nMmnmMn.w....
.F..nMMMn....F..
.RRRyyyGGGIIIUU.
.r..z..gg..j..u.
""")
ICONS['aquarium'] = art("""
................
.SSSSSSSSSSSSSS.
.SWiiiiiiiiiiIt.
.SWiIIIIhIIIIjt.
.SiIoIIIGhIIIjt.
.SiooOIOhIIyIjt.
.SoKoOOOGIyyYjt.
.SiooOIOhIIyIjt.
.SiIoIIIGIIIhjt.
.SiImIIIhGIhGjt.
.SimMmIIhIIIGjt.
.SaamaAaaaAaaat.
AAAaAAaaAaaaabbB
.BaabaabbabbbbB.
..BBbabbabbbBB..
....BBBBBBBB....
""")
ICONS['dungeon'] = on_land('dungeon', """
................
..SsgSssStssgT..
.SgSsssgssstsTT.
.SsKKKKKKKKKKtT.
.gsK67676767KtT.
.SsK7KoOOoK6KsT.
.ssK6OyYYyO7KtT.
.SgK7oYwwYo6KgT.
.SsK6KOyyOK7KtT.
.gsK76767676KtT.
.SsKKKKKKKKKKsT.
""", ('S', 's', 'g'), ('s', 't', 'T'), 'k')
ICONS['dungeon_large'] = art("""
..SgSsSsgssStT..
.SsssgssstssgsT.
SsKKKKKSsKKKKKtT
SgK6767gsKfFFKsT
ssKoYO6KKKVzVKtT
SsK7oy7KKKVVVKtT
SsK6767tgKKKKKgT
gsKKKKKssKKKKKtT
SssgKKsstsKKgstT
sSKKKKKssKKKKKtT
.sKFFfKgsK6767T.
.gKVzVKKKKOYo6T.
.sKVVVKKKK7yO7T.
..KKKKKstK6767..
..TsgsttsKKKKK..
....TTTTTTTT....
""")
ICONS['trial_chamber'] = art("""
.pppppppppppppp.
pOOooOoooOoooopp
pOoooooooooooopp
pooKKKKKKKKKKopp
pOoKTtTTTTtTKopp
poCKtKIiiIKTKocp
pOoKTIyYYyITKopp
pooKTiYwwYiTKopp
pOoKTiYwwYiTKopp
pocKTIyYYyITKoCp
pooKtKIiiIKtKopp
pOoKTTtTTtTTKopp
poCKKKKKKKKKKocp
pooooocooooooopp
ppppppppppppppQQ
.QQQQQQQQQQQQQQ.
""")
ICONS['jungle_temple'] = on_land('jungle_temple', """
................
......SsgT......
.....gsstTg.....
.....sskktT.....
....SssttttT....
...gGssgttTgT...
...hsssttttTG...
..SssgKKKKttTT..
..sGsKKyzKKtgT..
.gsshKKzyKKttTT.
.SgssKKKKKKhtgT.
""", ('v', 'G', 'h'), ('g', 'h', 'H'), 'H')
ICONS['ocean_monument'] = on_land('ocean_monument', """
.......CC.......
......CccL......
......CccL......
.....CcYYcL.....
.....CcYycL.....
...C.CccccL.C...
..CcCccccccLcL..
..CccccccccccL..
..ClClcLclcLlL..
.CcKcKcKKcKcKcL.
CccKcKcKKcKcKclL
""", ('i', 'I', 'j'), ('I', 'j', 'J'), 'J')
ICONS['ruined_portal'] = on_land('ruined_portal', """
................
....454.44......
...54455444.....
...44UuxuU44....
...45uUxxu54....
...44xuUuxu.....
...54UxuUxx.....
...44uuxxuU.4...
...45xUuuxu54...
.y.54uxUxuU44...
yzr4454454454rq.
""", ('R', 'r', 'q'), ('r', 'q', 'q'), 'Q')
ICONS['nether_fortress'] = on_land('nether_fortress', """
.q.q.q....q.q.q.
.qrqqQ....qrqqQ.
.qqQqQ....qqQqQ.
.qOyqQqqqqqOyqQ.
.qoOqQrqrqqoOqQ.
.rqqqqqqqqqqqqQ.
.qqQqqQqqQqqQqQ.
.qrqQQKKKKQrqqQ.
.qqqQKKKKKKqqqQ.
.qOyQKKOoKKqOyQ.
.qoOQKoyYoKqoOQ.
""", ('O', 'y', 'o'), ('r', 'q', 'q'), 'Q')
ICONS['bastion'] = on_land('bastion', """
.TT.TT.TT.TT.TT.
.tTTTkTTkTTkTkk.
.TyyyyyyyyyyyyK.
.TzzzzzzzzzzzzK.
.TTTkTTTTTkTTkK.
.TtTTyYyyzTTkTK.
.TTkTyKzKzTTTkK.
.TTTTyyzzzTkTkK.
.TyTTTyKzTTTyTK.
.TkTTKKKKKTTkTK.
.TTTkKKKKKTkTkK.
""", ('T', 'T', 'k'), ('T', 'k', 'k'), 'K')
ICONS['piglin_trading_post'] = on_land('piglin_trading_post', """
................
..yyTTyyTTyyTT..
.yyTTyyTTyyTTzz.
.zzkTzzkTzzkTZZ.
..T.MMMMMMM..T..
..T.mKmmmKm..T..
..TmmmMMmmmm.T..
..T.mmQmQmn..T..
..TyYz.wn.yyzT..
..zyyyyyyyyyyZ..
..TkTTkTTkTTkK..
""", ('r', 'r', 'q'), ('T', 'T', 'k'), 'K')
ICONS['end_city'] = on_land('end_city', """
...M............
..UUux.......A..
.UUUuux.....Aa..
..UYux......N...
..Uuux.x....N...
..UYuxx.UUuuuux.
..Uuux...Uuuux..
.UUUuuxx..uxx...
..UYuxUuux......
..UuuxUYux......
.UUKKuxuux......
""", END, ('2', '2', '3'), '3')
ICONS['dragon_trophy'] = on_land('dragon_trophy', """
.K............K.
KKK...4K.....KKK
KuK..4KKK....KuK
444..KuKK5...444
.4...KKKxK....4.
.45.4KKKKKK..45.
.45.KKxKKuK..45.
.45..KKKKK...45.
.45..UUuux...45.
.45...Uux....45.
.45.UUuuuxx..45.
""", END, ('2', '2', '3'), '3')
ICONS['return_portal'] = art("""
.11211112111212.
1122212222122223
1244444444444423
1245555555555423
1245KKwKKKuK5423
1245uKKKKKKK5423
1245KKKyyKKw5423
1245KKySTyKK5423
1245wKyTkyKK5423
1245KKKyyKuK5423
1245KuKKKKKK5423
1245KKKwKKKU5423
1245555555555423
1244444444444423
2122221222122233
.33323333233333.
""")
ICONS['end_portal'] = art("""
..122312231223..
..1Gg31Gg31Gg3..
12hhhHhhhHhhhH23
1GhKkKKKwKkKKhG3
1ghKKcKKKKKKChg3
33HkKKKlKKcKKH33
12hKKwKKKKKKKh23
1GhKlKKKCKKlKhG3
1ghKKKkKKKKKKhg3
33HKCKKKKlKwKH33
12hKKKKcKKKKKh23
1GhkKKKKKKkKchG3
1ghKwKKlKKKKKhg3
33HhhHhhhHhhhH33
..1Gg31Gg31Gg3..
..333333333333..
""")
ICONS['wither_arena'] = on_land('wither_arena', """
.......w........
.......w........
......wWi.......
......wWi.......
.wwwwwwWiiiii...
..WWWwwYwWii....
....iWwwWi......
......WWi.......
..C..wWiWi...C..
.4u4.wi..I..4u4.
.444.i....I.444.
""", ('4', '4', '5'), ('4', '5', '5'), 'K')
ICONS['stable'] = art("""
................
.......VV.......
.....VVFfVV.....
...VVFFFfffVV...
.VVFFfNNNNfffVV.
.NFFfNYyyzNffVN.
..FfFNyYzyNfVf..
..FfNNNNNNNNVf..
..FfNFVkkVFNVf..
..FfNVkVVkVNVf..
GvFfNkVfFVkNVfGh
gGGgNkVVfNkNgGgh
.DghDghDgDhdDde.
.EDdDddDdeddeeE.
..EEdDddeddeEE..
....EEEEEEEE....
""")
ICONS['witch_hut'] = art("""
................
......NN........
.....NVfN.TT....
....NVffVNtT....
...NVfVfVVNT....
..NVfVfVfVVN....
.NNNNNNNNNNNN...
...NffNVOyNV....
...NfFNfyONV.h..
...NffNfffNV.hg.
...NNNNNNNNN.h..
.h..N...N.N..h..
hgIIVIIjVIVIjgh.
hHgIIgGIIjIIjhHH
.HHhHhHhhHhHHHH.
...HHHHHHHHHH...
""")
ICONS['desert_temple'] = art("""
................
.......Aa.......
......AAab......
..Aa.AAAabb.Ab..
..oa.AooobbBob..
..Aa.AojobbBAb..
..AaAAooobbbAb..
..oaAAAAabbbob..
..AaAAkkkbbbAb..
.AAAAAkkkbbbbbB.
AAaAAaAKaAaababB
AaaAaaAaabaabbbB
.BabaabbabbabBB.
..BbbabbabbbBB..
....BBbbbbBB....
......BBBB......
""")
ICONS['chorus_forest'] = art("""
......MU........
.....UMUu..Uu...
......uu...uMu..
..Uu...u...xu...
.uMUu..ux..u....
..xu...uxuux....
...u..Uu.xx.....
...xuuux........
.....xUu....U...
......ux...uMu..
......Ux....u...
...YYYuxYYYAuA..
.AYYYAxxAYYAAab.
bAAaAAaAbAaAabbB
.BbabaabbabbbBB.
...BBbbBbBBBB...
""")
