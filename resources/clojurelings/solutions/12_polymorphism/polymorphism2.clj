(ns clojurelings.polymorphism2
  (:require [clojure.test :refer [deftest is]]))

(defprotocol Printable
  (render [this]))

(extend-type String
  Printable
  (render [this] (str "str:" this)))

(extend-type Long
  Printable
  (render [this] (str "num:" this)))

(extend-type nil
  Printable
  (render [_] "empty"))

(deftest protocols-test
  (is (= "str:hello" (render "hello")))
  (is (= "num:42" (render 42)))
  (is (= "empty" (render nil))))
