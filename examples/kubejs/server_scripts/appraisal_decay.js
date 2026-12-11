// 黄铀锭到青氰锭的衰变配方。输入使用矿物标签，覆盖所有模组的铀锭。
ServerEvents.recipes(event => {
    event.custom({
        type: 'appraisal:decay_generation',
        input: { tag: 'c:ingots/uranium' },
        output: { id: 'bigreactors:cyanite_ingot', count: 1 },
        time: 1200
    })
})
