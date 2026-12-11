// Configuración de Karma: ejecuta las pruebas y genera el informe de cobertura
module.exports = function (config) {
  config.set({
    frameworks: ['jasmine'],
    plugins: [
      require('karma-jasmine'),
      require('karma-chrome-launcher'),
      require('karma-jasmine-html-reporter'),
      require('karma-coverage'),
    ],
    coverageReporter: {
      dir: require('path').join(__dirname, './coverage/cinemaforo-front'),
      subdir: '.',
      // html = informe para ver en el navegador
      // lcovonly = el archivo lcov.info que lee SonarQube
      // text-summary = el resumen que ves en la terminal
      reporters: [{ type: 'html' }, { type: 'lcovonly' }, { type: 'text-summary' }],
    },
    reporters: ['progress', 'kjhtml'],
    browsers: ['Chrome'],
    restartOnFileChange: true,
  });
};
