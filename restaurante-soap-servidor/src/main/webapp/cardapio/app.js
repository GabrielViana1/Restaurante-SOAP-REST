// Cardápio digital: busca os produtos em JSON e monta os cards.
// O caminho é relativo, então funciona igual no SOAP (/restaurante/cardapio)
// e no REST (/cardapio): os dois respondem em ../api/public/cardapio
const API = '../api/public/cardapio';

let produtos = [];
let categoriaAtual = 'Todas';

const moeda = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' });

// Mostra o número da mesa que veio no QR Code (?mesa=2)
const mesa = new URLSearchParams(location.search).get('mesa');
if (mesa) document.getElementById('mesa').textContent = 'Mesa ' + mesa;

async function carregar() {
  try {
    const resposta = await fetch(API);
    if (!resposta.ok) throw new Error('HTTP ' + resposta.status);
    produtos = await resposta.json();
    montarCategorias();
    mostrar();
  } catch (erro) {
    document.getElementById('mensagem').textContent =
      'Não foi possível carregar o cardápio. Tente novamente mais tarde.';
    console.error(erro);
  }
}

function montarCategorias() {
  const nav = document.getElementById('categorias');
  nav.innerHTML = '';
  const nomes = ['Todas', ...new Set(produtos.map(p => p.categoriaNome))];
  for (const nome of nomes) {
    const botao = document.createElement('button');
    botao.textContent = nome;
    if (nome === categoriaAtual) botao.classList.add('ativo');
    botao.onclick = () => { categoriaAtual = nome; montarCategorias(); mostrar(); };
    nav.appendChild(botao);
  }
}

function mostrar() {
  const termo = document.getElementById('busca').value.toLowerCase();
  const lista = produtos.filter(p =>
    (categoriaAtual === 'Todas' || p.categoriaNome === categoriaAtual) &&
    (p.nome + ' ' + p.descricao).toLowerCase().includes(termo));

  const secao = document.getElementById('produtos');
  secao.innerHTML = '';
  document.getElementById('mensagem').textContent = lista.length ? '' : 'Nenhum produto encontrado.';

  for (const p of lista) {
    const card = document.createElement('article');
    card.className = 'card';

    const img = document.createElement('img');
    img.src = p.imagem;
    img.alt = p.nome;

    const info = document.createElement('div');
    const titulo = document.createElement('h3');
    titulo.textContent = p.nome;                         // textContent = seguro contra HTML
    const desc = document.createElement('p');
    desc.textContent = p.descricao + (p.porcao ? ' · ' + p.porcao : '');
    const preco = document.createElement('span');
    preco.className = 'preco';
    preco.textContent = moeda.format(p.preco);

    info.append(titulo, desc, preco);
    card.append(img, info);
    secao.appendChild(card);
  }
}

document.getElementById('busca').addEventListener('input', mostrar);
carregar();
