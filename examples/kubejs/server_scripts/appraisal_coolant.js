// 熔岩发电机，冷却液列表补上通用机械的液态钠。
ServerEvents.recipes(event => {
    event.custom({
        type: 'appraisal:coolant',
        fluid: 'mekanism:sodium',
        efficiency: 1.4
    })
})
