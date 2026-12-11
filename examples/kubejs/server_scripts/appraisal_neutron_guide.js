// 青氰锭在中子引导塔中转化为黄铀锭。
ServerEvents.recipes(event => {
  event.custom({
    type: 'appraisal:neutron_guide',
    input: { item: 'bigreactors:cyanite_ingot' },
    results: [
      { item: 'bigreactors:yellorium_ingot', weight: 100 }
    ],
    time: 2000
  }).id('appraisal:cyanite_to_yellorium')
})
